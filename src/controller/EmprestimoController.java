package controller;

import static spark.Spark.*;
import spark.Request;
import spark.Response;
import spark.Route;
import spark.Filter;

import com.google.gson.Gson;

import dao.EmprestimoDAO;
import model.Emprestimo;


public class EmprestimoController {
    
    // instancia do DAO e o GSON
    private static final EmprestimoDAO dao = new EmprestimoDAO();
    private static final Gson gson = new Gson();

    // constante para garantir que todas as respostas sejam JSON
    private static final String APPLICATION_JSON = "application/json";

    public static void main(String[] args) {
        
        // configuração do Servidor
        port(4567); // Define a porta da API. Acesso via http://localhost:4567

        // filtro para definir o tipo de conteúdo como JSON
        after(new Filter() {
            @Override
            public void handle(Request request, Response response) {
                response.type(APPLICATION_JSON);
            }
        });

        // GET /emprestimos - Buscar todos
        get("/emprestimos", new Route() {
            @Override
            public Object handle(Request request, Response response) {
                return gson.toJson(dao.buscarTodos());
            }
        });

        // GET /clientes/:id - Buscar por ID
        get("/emprestimos/:id", new Route() {
            @Override
            public Object handle(Request request, Response response) {
                try {
                    // converter o parâmetro da URL (String) para Long, que é o tipo do ID
                    Long id = Long.parseLong(request.params(":id"));

                    Emprestimo emprestimo = dao.buscarPorId(id); // Usa o Long ID

                    if (emprestimo != null) {
                        return gson.toJson(emprestimo);
                    } else {
                        response.status(404); // Not Found
                        return "{\"mensagem\": \"Emprestimo com ID " + id + " não encontrado\"}";
                    }
                } catch (NumberFormatException e) {
                    response.status(400); // Bad Request
                    return "{\"mensagem\": \"Formato de ID inválido.\"}";
                }
            }
        });

        // POST /produtos - Criar novo produto
        post("/emprestimos", new Route() {
            @Override
            public Object handle(Request request, Response response) {
                try {
                    Emprestimo novoEmprestimo = gson.fromJson(request.body(), Emprestimo.class);
                    dao.inserir(novoEmprestimo);

                    response.status(201); // Created
                    return gson.toJson(novoEmprestimo);
                } catch (Exception e) {
                    response.status(500);
                    System.err.println("Erro ao processar requisição POST: " + e.getMessage());
                    e.printStackTrace();
                    return "{\"mensagem\": \"Erro ao criar emprestimo.\"}";
                }
            }
        });

        // PUT /clientes/:id - Atualizar cliente existente
        put("/emprestimos/:id", new Route() {
            @Override
            public Object handle(Request request, Response response) {
                try {
                    Long id = Long.parseLong(request.params(":id")); // Usa Long

                    if (dao.buscarPorId(id) == null) {
                        response.status(404);
                        return "{\"mensagem\": \"Emprestimo não encontrado para atualização.\"}";
                    }

                    Emprestimo emprestimoParaAtualizar = gson.fromJson(request.body(), Emprestimo.class);
                    emprestimoParaAtualizar.setId(id); // garante que o ID da URL seja usado

                    dao.atualizar(emprestimoParaAtualizar);

                    response.status(200); // OK
                    return gson.toJson(emprestimoParaAtualizar);

                } catch (NumberFormatException e) {
                    response.status(400); // Bad Request
                    return "{\"mensagem\": \"Formato de ID inválido.\"}";
                } catch (Exception e) {
                    response.status(500);
                    System.err.println("Erro ao processar requisição PUT: " + e.getMessage());
                    e.printStackTrace();
                    return "{\"mensagem\": \"Erro ao atualizar emprestimo.\"}";
                }
            }
        });

        // DELETE /clientes/:id - Deletar um cliente
        delete("/emprestimos/:id", new Route() {
            @Override
            public Object handle(Request request, Response response) {
                try {
                    Long id = Long.parseLong(request.params(":id")); // Usa Long

                    if (dao.buscarPorId(id) == null) {
                        response.status(404);
                        return "{\"mensagem\": \"Emprestimo não encontrado para exclusão.\"}";
                    }

                    dao.deletar(id); // Usa o Long ID

                    response.status(204); // No Content
                    return ""; // Corpo vazio

                } catch (NumberFormatException e) {
                    response.status(400);
                    return "{\"mensagem\": \"Formato de ID inválido.\"}";
                }
            }
        });

        System.out.println("API de Emprestimos iniciada na porta 4567. Acesse: http://localhost:4567/emprestimos");
    }
}
