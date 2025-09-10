package servico;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import parte1.Endereco;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class viacepservico {

    public Endereco buscarEnderecoPorCep(String cep) throws IOException {
        String urlString = "https://viacep.com.br/ws/" + cep + "/json/";

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.connect();

        int responseCode = conn.getResponseCode();

        if (responseCode != 200) {
            throw new IOException("Erro ao consultar ViaCEP: código " + responseCode);
        }

        Scanner scanner = new Scanner(url.openStream());
        StringBuilder json = new StringBuilder();
        while (scanner.hasNext()) {
            json.append(scanner.nextLine());
        }
        scanner.close();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.readTree(json.toString());

        if (node.has("erro") && node.get("erro").asBoolean()) {
            return null;
        }

        Endereco endereco = new Endereco();
        endereco.setCep(cep);
        endereco.setLogradouro(node.get("logradouro").asText());
        endereco.setBairro(node.get("bairro").asText());
        endereco.setCidade(node.get("localidade").asText());
        endereco.setEstado(node.get("uf").asText());

        return endereco;
    }
}
