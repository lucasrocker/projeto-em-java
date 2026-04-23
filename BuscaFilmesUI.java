import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.net.http.*;

public class BuscaFilmesUI {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        JFrame frame = new JFrame("Busca de Filmes");
        frame.setSize(1000, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(new Color(20, 20, 20));
        navbar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel tituloApp = new JLabel("🎬 Busca de Filmes");
        tituloApp.setForeground(Color.WHITE);
        tituloApp.setFont(new Font("Arial", Font.BOLD, 18));

        navbar.add(tituloApp, BorderLayout.WEST);

        JPanel principal = new JPanel();
        principal.setLayout(new BoxLayout(principal, BoxLayout.Y_AXIS));
        principal.setBackground(new Color(35, 35, 35));
        principal.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel label = new JLabel("Digite o nome do filme");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField campo = new JTextField();
        campo.setMaximumSize(new Dimension(400, 35));
        campo.setFont(new Font("Arial", Font.PLAIN, 14));
        campo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton botao = new JButton("Buscar");
        botao.setBackground(new Color(70, 130, 180));
        botao.setForeground(Color.BLACK);
        botao.setFocusPainted(false);
        botao.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton limpar = new JButton("Limpar");
        limpar.setBackground(new Color(100, 100, 100));
        limpar.setForeground(Color.BLACK);
        limpar.setFocusPainted(false);
        limpar.setAlignmentX(Component.CENTER_ALIGNMENT);

        principal.add(label);
        principal.add(Box.createVerticalStrut(15));
        principal.add(campo);
        principal.add(Box.createVerticalStrut(15));
        principal.add(botao);
        principal.add(Box.createVerticalStrut(10));
        principal.add(limpar);

        JTextArea resultado = new JTextArea();
        resultado.setFont(new Font("Consolas", Font.PLAIN, 14));
        resultado.setForeground(Color.WHITE);
        resultado.setBackground(new Color(25, 25, 25));
        resultado.setLineWrap(true);
        resultado.setWrapStyleWord(true);
        resultado.setEditable(false);

        JScrollPane scroll = new JScrollPane(resultado);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultado"));

        botao.addActionListener(e -> {
            try {
                String filme = campo.getText().trim().replace(" ", "+");

                if (filme.isEmpty()) {
                    resultado.setText("Digite um nome de filme!");
                    return;
                }

                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("http://www.omdbapi.com/?t=" + filme + "&apikey=32409f25"))
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                String json = response.body();

                if (json.contains("\"Response\":\"False\"")) {
                    resultado.setText("Filme não encontrado!");
                    return;
                }

                String titulo = extrair(json, "Title");
                String ano = extrair(json, "Year");
                String genero = extrair(json, "Genre");
                String nota = extrair(json, "imdbRating");
                String sinopse = extrair(json, "Plot");

                resultado.setText(
                        "Título: " + titulo + "\n" +
                        "Ano: " + ano + "\n" +
                        "Gênero: " + genero + "\n" +
                        "Nota (IMDB): " + nota + "\n\n" +
                        "Sinopse: " + sinopse
                );

            } catch (Exception ex) {
                resultado.setText("Erro ao buscar o filme!");
            }
        });

        limpar.addActionListener(e -> {
            campo.setText("");
            resultado.setText("");
        });

        frame.add(navbar, BorderLayout.NORTH);
        frame.add(principal, BorderLayout.WEST);
        frame.add(scroll, BorderLayout.CENTER);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static String extrair(String json, String chave) {
        try {
            String busca = "\"" + chave + "\":\"";
            int inicio = json.indexOf(busca) + busca.length();
            int fim = json.indexOf("\"", inicio);
            return json.substring(inicio, fim);
        } catch (Exception e) {
            return "Não disponível";
        }
    }
}