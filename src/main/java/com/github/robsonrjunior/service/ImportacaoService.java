package com.github.robsonrjunior.service;

import com.github.robsonrjunior.dto.ImportacaoUfDTO;
import com.github.robsonrjunior.provider.LocalidadesProvider;
import com.github.robsonrjunior.provider.MunicipioExterno;
import com.github.robsonrjunior.provider.UfExterna;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.sql.DataSource;

@ApplicationScoped
public class ImportacaoService {

    private static final int CONCORRENCIA = 5;
    private static final int TAMANHO_LOTE = 1000;
    private static final Pattern NOME_INDICE = Pattern.compile("(?i)create\\s+(?:unique\\s+)?index\\s+(\\S+)");

    private final LocalidadesProvider provider;
    private final DataSource dataSource;

    public ImportacaoService(LocalidadesProvider provider, DataSource dataSource) {
        this.provider = provider;
        this.dataSource = dataSource;
    }

    public List<ImportacaoUfDTO> importar() {
        List<UfExterna> ufs;
        try {
            ufs = provider.buscarUfs();
        } catch (RuntimeException e) {
            throw new ColetaUfsException("Falha ao buscar a lista de UFs: " + e.getMessage(), e);
        }
        List<ColetaUf> coletas = coletarMunicipios(ufs);
        gravar(coletas);
        return coletas.stream()
                .sorted(Comparator.comparing(coleta -> coleta.uf().sigla()))
                .map(coleta -> new ImportacaoUfDTO(coleta.uf().sigla(), true, coleta.erro() == null,
                        coleta.municipios().size(), coleta.erro()))
                .toList();
    }

    private record ColetaUf(UfExterna uf, List<MunicipioExterno> municipios, String erro) {
    }

    private List<ColetaUf> coletarMunicipios(List<UfExterna> ufs) {
        try (ExecutorService pool = Executors.newFixedThreadPool(CONCORRENCIA)) {
            List<Future<ColetaUf>> futuros = ufs.stream()
                    .map(uf -> pool.submit(() -> coletarUf(uf)))
                    .toList();
            List<ColetaUf> coletas = new ArrayList<>(futuros.size());
            for (Future<ColetaUf> futuro : futuros) {
                try {
                    coletas.add(futuro.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Coleta de municípios interrompida", e);
                } catch (ExecutionException e) {
                    throw new IllegalStateException("Falha inesperada na coleta de municípios", e.getCause());
                }
            }
            return coletas;
        }
    }

    private ColetaUf coletarUf(UfExterna uf) {
        try {
            return new ColetaUf(uf, provider.buscarMunicipios(uf.sigla()), null);
        } catch (RuntimeException e) {
            return new ColetaUf(uf, List.of(), e.getMessage());
        }
    }

    private void gravar(List<ColetaUf> coletas) {
        try (Connection conexao = dataSource.getConnection()) {
            conexao.setAutoCommit(false);
            try {
                prepararTabelasTemporarias(conexao);
                inserirDados(conexao, coletas);
                efetivarSwap(conexao);
                conexao.commit();
            } catch (Exception e) {
                conexao.rollback();
                throw new IllegalStateException("Falha ao gravar os dados importados: " + e.getMessage(), e);
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Falha de acesso ao banco durante a importação: " + e.getMessage(), e);
        }
    }

    private void prepararTabelasTemporarias(Connection conexao) throws SQLException {
        try (Statement st = conexao.createStatement()) {
            st.executeUpdate("drop table if exists cidade_tmp");
            st.executeUpdate("drop table if exists estado_tmp");
            st.executeUpdate("drop table if exists cidade_old");
            st.executeUpdate("drop table if exists estado_old");
            st.executeUpdate(renomear(lerDdlTabela(conexao, "estado"), "estado", "estado_tmp"));
            st.executeUpdate(renomear(lerDdlTabela(conexao, "cidade"), "cidade", "cidade_tmp", "estado", "estado_tmp"));
            for (String ddl : lerDdlIndices(conexao, "estado")) {
                criarIndiceTemporario(st, renomear(ddl, "estado", "estado_tmp"));
            }
            for (String ddl : lerDdlIndices(conexao, "cidade")) {
                criarIndiceTemporario(st, renomear(ddl, "cidade", "cidade_tmp", "estado", "estado_tmp"));
            }
        }
    }

    private String lerDdlTabela(Connection conexao, String tabela) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement(
                "select sql from sqlite_master where type = 'table' and lower(name) = lower(?)")) {
            ps.setString(1, tabela);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Tabela não encontrada no banco: " + tabela);
                }
                return rs.getString(1);
            }
        }
    }

    private List<String> lerDdlIndices(Connection conexao, String tabela) throws SQLException {
        List<String> ddls = new ArrayList<>();
        try (PreparedStatement ps = conexao.prepareStatement(
                "select sql from sqlite_master where type = 'index' and lower(tbl_name) = lower(?) and sql is not null")) {
            ps.setString(1, tabela);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ddls.add(rs.getString(1));
                }
            }
        }
        return ddls;
    }

    private void criarIndiceTemporario(Statement st, String ddl) throws SQLException {
        Matcher matcher = NOME_INDICE.matcher(ddl);
        if (!matcher.find()) {
            throw new IllegalStateException("DDL de índice não reconhecido: " + ddl);
        }
        String nomeOriginal = matcher.group(1);
        String nomeTemporario = "tmp_" + nomeOriginal.replaceFirst("^(tmp_)+", "");
        st.executeUpdate("drop index if exists " + nomeTemporario);
        st.executeUpdate(new StringBuilder(ddl)
                .replace(matcher.start(1), matcher.end(1), nomeTemporario)
                .toString());
    }

    private String renomear(String sql, String... dePara) {
        String resultado = sql;
        for (int i = 0; i < dePara.length; i += 2) {
            resultado = resultado.replaceAll("(?i)\\b" + Pattern.quote(dePara[i]) + "\\b",
                    Matcher.quoteReplacement(dePara[i + 1]));
        }
        return resultado;
    }

    private void inserirDados(Connection conexao, List<ColetaUf> coletas) throws SQLException {
        try (PreparedStatement insereEstado = conexao.prepareStatement(
                "insert into estado_tmp (id, codigoIbge, nome, sigla) values (?, ?, ?, ?)");
             PreparedStatement insereCidade = conexao.prepareStatement(
                     "insert into cidade_tmp (id, codigoIbge, nome, estado_id) values (?, ?, ?, ?)")) {
            long idEstado = 0;
            long idCidade = 0;
            for (ColetaUf coleta : coletas) {
                idEstado++;
                insereEstado.setLong(1, idEstado);
                insereEstado.setInt(2, coleta.uf().codigoIbge());
                insereEstado.setString(3, coleta.uf().nome());
                insereEstado.setString(4, coleta.uf().sigla());
                insereEstado.addBatch();
                for (MunicipioExterno municipio : coleta.municipios()) {
                    idCidade++;
                    insereCidade.setLong(1, idCidade);
                    insereCidade.setInt(2, municipio.codigoIbge());
                    insereCidade.setString(3, municipio.nome());
                    insereCidade.setLong(4, idEstado);
                    insereCidade.addBatch();
                    if (idCidade % TAMANHO_LOTE == 0) {
                        insereCidade.executeBatch();
                    }
                }
            }
            insereEstado.executeBatch();
            insereCidade.executeBatch();
        }
    }

    private void efetivarSwap(Connection conexao) throws SQLException {
        try (Statement st = conexao.createStatement()) {
            st.executeUpdate("alter table cidade rename to cidade_old");
            st.executeUpdate("alter table estado rename to estado_old");
            st.executeUpdate("alter table estado_tmp rename to estado");
            st.executeUpdate("alter table cidade_tmp rename to cidade");
            st.executeUpdate("drop table cidade_old");
            st.executeUpdate("drop table estado_old");
        }
    }

}
