package dao;

import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;

public class DAO<E> {

    private static EntityManagerFactory emf;
    private EntityManager em;
    private Class<E> classe;

    static {
        try {
            emf = Persistence.createEntityManagerFactory("neondb");
            System.out.println("✅ EntityManagerFactory criado com sucesso!");
        } catch (Exception e) {
            System.err.println("❌ Erro ao criar EntityManagerFactory: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public DAO() {
        this(null);
    }

    public DAO(Class<E> classe) {
        this.classe = classe;
        if (emf != null && emf.isOpen()) {
            em = emf.createEntityManager();
        } else {
            System.err.println("❌ EntityManagerFactory não está disponível");
            throw new IllegalStateException("EntityManagerFactory não está disponível");
        }
    }

    public DAO<E> abrirTransacao() {
        if (em != null) {
            em.getTransaction().begin();
        }
        return this;
    }

    public DAO<E> fecharTransacao() {
        if (em != null && em.getTransaction().isActive()) {
            em.getTransaction().commit();
        }
        return this;
    }

    public DAO<E> incluirE(E entidade) {
        if (em != null) {
            em.persist(entidade);
        }
        return this;
    }

    public DAO<E> incluirTransacional(E entidade) {
        try {
            return this.abrirTransacao().incluirE(entidade).fecharTransacao();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erro ao incluir entidade: " + e.getMessage(), e);
        }
    }

    public List<E> obterTodos(int quantidade, int deslocamento) {
        if (classe == null) {
            throw new UnsupportedOperationException("Classe nula");
        }
        if (em == null) {
            throw new IllegalStateException("EntityManager não disponível");
        }
        
        String jpql = "select e from " + classe.getName() + " e";
        TypedQuery<E> query = em.createQuery(jpql, classe);
        query.setMaxResults(quantidade);
        query.setFirstResult(deslocamento);
        return query.getResultList();
    }

    public E obterPorID(Object id) {
        if (classe == null) {
            throw new UnsupportedOperationException("Classe nula");
        }
        if (em == null) {
            throw new IllegalStateException("EntityManager não disponível");
        }
        return em.find(classe, id);
    }

    private DAO<E> removerPorId(Long id) {
        if (classe == null) {
            throw new UnsupportedOperationException("Classe nula");
        }
        E entidade = em.find(classe, id);
        if (entidade != null) {
            em.remove(entidade);
        }
        return this;
    }

    public DAO<E> removerPorIdTransacional(Long id) {
        try {
            return this.abrirTransacao().removerPorId(id).fecharTransacao();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erro ao remover entidade: " + e.getMessage(), e);
        }
    }

    private DAO<E> atualizar(E entidade) {
        if (em != null) {
            em.merge(entidade);
        }
        return this;
    }

    public DAO<E> atualizarTransacional(E entidade) {
        try {
            return this.abrirTransacao().atualizar(entidade).fecharTransacao();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erro ao atualizar entidade: " + e.getMessage(), e);
        }
    }

    public void fecharEm() {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }

    public List<E> consultar(String jpql, Object parametro) {
        if (em == null) {
            throw new IllegalStateException("EntityManager não disponível");
        }
        
        TypedQuery<E> query = em.createQuery(jpql, classe);
        
        if (jpql.contains(":")) {
            String paramName = extractFirstParameterName(jpql);
            if (paramName != null) {
                query.setParameter(paramName, parametro);
            } else {
                query.setParameter(1, parametro);
            }
        } else {
            query.setParameter(1, parametro);
        }
        
        return query.getResultList();
    }

    private String extractFirstParameterName(String jpql) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(":(\\w+)");
        java.util.regex.Matcher matcher = pattern.matcher(jpql);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    public List<E> consultar(String jpql, Object... parametros) {
        if (em == null) {
            throw new IllegalStateException("EntityManager não disponível");
        }
        
        TypedQuery<E> query = em.createQuery(jpql, classe);
        
        if (parametros != null) {
            if (jpql.contains(":")) {
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(":(\\w+)");
                java.util.regex.Matcher matcher = pattern.matcher(jpql);
                int index = 0;
                while (matcher.find() && index < parametros.length) {
                    query.setParameter(matcher.group(1), parametros[index]);
                    index++;
                }
            } else {
                for (int i = 0; i < parametros.length; i++) {
                    query.setParameter(i + 1, parametros[i]);
                }
            }
        }
        return query.getResultList();
    }

    // Método para verificar se a conexão está funcionando
    public boolean testarConexao() {
        try {
            if (em != null && em.isOpen()) {
                em.createNativeQuery("SELECT 1").getSingleResult();
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("❌ Erro ao testar conexão: " + e.getMessage());
            return false;
        }
    }
}
