import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws IOException {
        // Cloud-Anbieter wie Render übergeben den Port per Umgebungsvariable "PORT"
        int port = 8080; // Standardwert für deinen PC
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isEmpty()) {
            port = Integer.parseInt(envPort);
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new FormularHandler());
        server.setExecutor(null);
        server.start();

        System.out.println("🚀 Dein Freundebuch-Server läuft auf Port: " + port);
    }

    static class FormularHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();

            if (method.equalsIgnoreCase("GET")) {
                String htmlFormular = getFormularHtml();
                byte[] response = htmlFormular.getBytes(StandardCharsets.UTF_8);

                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, response.length);
                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();
            }
            else if (method.equalsIgnoreCase("POST")) {
                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                BufferedReader br = new BufferedReader(isr);
                String formData = br.readLine();

                Map<String, String> antworten = parseFormData(formData);

                String name = antworten.getOrDefault("name", "Unbekannt").trim();
                String alter = antworten.getOrDefault("alter", "-");
                String spitzname = antworten.getOrDefault("spitzname", "-");
                String hobbys = antworten.getOrDefault("hobbys", "-");
                String magIch = antworten.getOrDefault("magIch", "-");
                String magIchNicht = antworten.getOrDefault("magIchNicht", "-");
                String kennenlernen = antworten.getOrDefault("kennenlernen", "-");
                String verbindung = antworten.getOrDefault("verbindung", "-");
                String kilianIst = antworten.getOrDefault("kilianIst", "-");

                if (!name.isEmpty() && !name.equalsIgnoreCase("Unbekannt")) {
                    try {
                        // Erstelle einen Ordner namens "eintraege" im aktuellen Verzeichnis
                        File ordner = new File("eintraege");
                        if (!ordner.exists()) {
                            ordner.mkdir();
                        }

                        // Speichere die Datei in diesem Ordner. Sonderzeichen im Namen werden entfernt, um Fehler zu vermeiden.
                        String dateiName = name.replaceAll("[^a-zA-Z0-9.-]", "_");
                        String pfad = "eintraege/Freundebuch_" + dateiName + ".html";
                        FileWriter fileWriter = new FileWriter(pfad);
                        PrintWriter pw = new PrintWriter(fileWriter);

                        pw.println("<html><head><meta charset='UTF-8'><style>");
                        pw.println("body { font-family: 'Segoe UI', sans-serif; background-color: #fcf8f2; padding: 40px; }");
                        pw.println(".buchseite { background: white; border: 3px solid #dfb38e; border-radius: 15px; padding: 35px; max-width: 650px; margin: 0 auto; box-shadow: 0 4px 15px rgba(0,0,0,0.1); }");
                        pw.println("h1 { text-align: center; color: #b86b45; font-size: 28px; border-bottom: 2px dashed #dfb38e; padding-bottom: 15px; margin-top: 0; }");
                        pw.println(".eintrag { margin-bottom: 20px; font-size: 16px; line-height: 1.6; color: #4a3b32; }");
                        pw.println(".frage { font-weight: bold; color: #b86b45; display: block; margin-bottom: 3px; }");
                        pw.println(".antwort { background-color: #fffdfa; border-left: 4px solid #dfb38e; padding: 8px 12px; margin: 0; border-radius: 0 8px 8px 0; font-style: italic; }");
                        pw.println(".fusszeile { text-align: center; font-size: 12px; color: #a18e83; border-top: 1px solid #eee; padding-top: 15px; margin-top: 30px; }");
                        pw.println("</style></head><body>");
                        pw.println("<div class='buchseite'>");
                        pw.println("<h1>✨ Mein Freundebuch Eintrag ✨</h1>");
                        pw.println("<div class='eintrag'><span class='frage'>Mein Name:</span><div class='antwort'>" + name + "</div></div>");
                        pw.println("<div class='eintrag'><span class='frage'>Mein Alter:</span><div class='antwort'>" + alter + " Jahre</div></div>");
                        pw.println("<div class='eintrag'><span class='frage'>Mein Spitzname:</span><div class='antwort'>" + spitzname + "</div></div>");
                        pw.println("<div class='eintrag'><span class='frage'>Meine Hobbys:</span><div class='antwort'>" + hobbys + "</div></div>");
                        pw.println("<div class='eintrag'><span class='frage'>Das mag ich besonders gern:</span><div class='antwort'>" + magIch + "</div></div>");
                        pw.println("<div class='eintrag'><span class='frage'>Das mag ich nicht so gern:</span><div class='antwort'>" + magIchNicht + "</div></div>");
                        pw.println("<div class='eintrag'><span class='frage'>So haben wir uns kennengelernt:</span><div class='antwort'>" + kennenlernen + "</div></div>");
                        pw.println("<div class='eintrag'><span class='frage'>Das verbinde ich mit dir:</span><div class='antwort'>" + verbindung + "</div></div>");
                        pw.println("<div class='eintrag'><span class='frage'>Kilian ist...</span><div class='antwort'>" + kilianIst + "</div></div>");
                        pw.println("<div class='fusszeile'>Generiert am Server • Erinnerungen fürs Leben</div>");
                        pw.println("</div></body></html>");
                        pw.close();

                        System.out.println("Neuer Eintrag gespeichert: " + pfad);
                    } catch (IOException e) {
                        System.out.println("Fehler beim Schreiben der Datei.");
                    }
                }

                String dankeHtml = "<html><head><meta charset='UTF-8'><style>body{font-family:sans-serif; text-align:center; padding:50px; background:#fcf8f2;} .box{background:white; padding:30px; border-radius:10px; display:inline-block; box-shadow:0 2px 10px rgba(0,0,0,0.1);}</style></head><body><div class='box'><h1>Vielen Dank! ❤️</h1><p>Dein Eintrag wurde erfolgreich an Kilian übermittelt.</p></div></body></html>";
                byte[] response = dankeHtml.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, response.length);
                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();
            }
        }

        private String getFormularHtml() {
            return "<html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                    "<style>" +
                    "body { font-family: sans-serif; background-color: #f7f9fa; margin: 0; padding: 20px; }" +
                    ".form-container { background: white; max-width: 500px; margin: 0 auto; padding: 25px; border-radius: 8px; box-shadow: 0 4px 10px rgba(0,0,0,0.05); }" +
                    "h2 { text-align: center; color: #b86b45; }" +
                    "label { font-weight: bold; display: block; margin-top: 15px; margin-bottom: 5px; color: #333; }" +
                    "input[type=text], textarea { width: 100%; padding: 10px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box; font-size: 14px; }" +
                    "button { width: 100%; background-color: #b86b45; color: white; border: none; padding: 12px; margin-top: 25px; border-radius: 4px; font-size: 16px; cursor: pointer; font-weight: bold; }" +
                    "button:hover { background-color: #9e5937; }" +
                    "</style></head><body>" +
                    "<div class='form-container'>" +
                    "<h2>✍️ Trag dich in mein Freundebuch ein</h2>" +
                    "<form action='/' method='POST'>" +
                    "<label>Wie lautet dein Name?</label><input type='text' name='name' required>" +
                    "<label>Wie alt bist du?</label><input type='text' name='alter'>" +
                    "<label>Wie lautet dein Spitzname?</label><input type='text' name='spitzname'>" +
                    "<label>Was sind deine Hobbys?</label><input type='text' name='hobbys'>" +
                    "<label>Was magst du besonders gern?</label><textarea name='magIch' rows='2'></textarea>" +
                    "<label>Was magst du nicht besonders gern?</label><textarea name='magIchNicht' rows='2'></textarea>" +
                    "<label>Wie hast du mich kennengelernt?</label><textarea name='kennenlernen' rows='2'></textarea>" +
                    "<label>Was verbindest du mit mir?</label><textarea name='verbindung' rows='2'></textarea>" +
                    "<label>Kilian ist...?</label><input type='text' name='kilianIst'>" +
                    "<button type='submit'>Eintrag abschicken ✨</button>" +
                    "</form></div></body></html>";
        }

        private Map<String, String> parseFormData(String formData) {
            Map<String, String> result = new HashMap<>();
            if (formData == null || formData.isEmpty()) return result;
            String[] pairs = formData.split("&");
            for (String pair : pairs) {
                String[] idx = pair.split("=");
                if (idx.length == 2) {
                    String key = URLDecoder.decode(idx[0], StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(idx[1], StandardCharsets.UTF_8);
                    result.put(key, value);
                }
            }
            return result;
        }
    }
}