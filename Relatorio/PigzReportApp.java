
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class PigzReportApp extends JFrame {

    private JTextField merchantField;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTextField tokenField;
    private JTextField destinationField;
    private JComboBox<String> shippingBox;
    private JProgressBar progressBar;

    public PigzReportApp() {

        setTitle("Pigz - Gerador de Relatório");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ================= CAMPOS =================

        merchantField = new JTextField("");
        startDateField = new JTextField("");
        endDateField = new JTextField("");
        tokenField = new JTextField();
        destinationField = new JTextField();
        destinationField.setEditable(false);

        shippingBox = new JComboBox<>(new String[]{
                "DIGITAL_VOUCHER",
                "DELIVERY",
                "TAKE_AWAY"
        });

        JButton selectButton = new JButton("Selecionar Destino");
        JButton executeButton = new JButton("Gerar Relatório");

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(false);

        int y = 0;

        addField(panel, gbc, y++, "Merchant ID:", merchantField);
        addField(panel, gbc, y++, "Data Inicial (dd/MM/yyyy):", startDateField);
        addField(panel, gbc, y++, "Data Final (dd/MM/yyyy):", endDateField);
        addField(panel, gbc, y++, "Shipping Type:", shippingBox);
        addField(panel, gbc, y++, "Bearer Token:", tokenField);

        // Destino
        gbc.gridx = 0; gbc.gridy = y;
        panel.add(new JLabel("Salvar em:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(destinationField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panel.add(selectButton, gbc);

        y++;

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 3;
        panel.add(executeButton, gbc);

        y++;

        gbc.gridy = y;
        panel.add(progressBar, gbc);

        add(panel);

        // ================= AÇÕES =================

        selectButton.addActionListener(e -> selecionarDestino());
        executeButton.addActionListener(this::executarRequest);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int y,
                          String label, JComponent field) {

        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.gridwidth = 2;
        panel.add(field, gbc);

        gbc.gridwidth = 1;
    }

    private void selecionarDestino() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Escolher local para salvar o PDF");
        chooser.setSelectedFile(new File("relatorio.pdf"));

        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            destinationField.setText(
                    chooser.getSelectedFile().getAbsolutePath()
            );
        }
    }

    private void executarRequest(ActionEvent e) {

        if (destinationField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Selecione o destino do arquivo primeiro.");
            return;
        }

        new Thread(() -> {
            try {

                SwingUtilities.invokeLater(() ->
                        progressBar.setIndeterminate(true)
                );

                String merchant = merchantField.getText();
                String start = URLEncoder.encode(startDateField.getText(),
                        StandardCharsets.UTF_8);
                String end = URLEncoder.encode(endDateField.getText(),
                        StandardCharsets.UTF_8);
                String shipping = shippingBox.getSelectedItem().toString();
                String token = tokenField.getText();

                String urlString =
                        "https://merchant-api.pigz.com.br/admin/api/partner/merchant/"
                                + merchant +
                                "/report/detailed?start=" + start +
                                "&end=" + end +
                                "&printType=pdf" +
                                "&time_start=00:00" +
                                "&time_end=23:59" +
                                "&shippingType=" + shipping;

                URL url = new URL(urlString);
                HttpURLConnection conn =
                        (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("GET");

                // HEADERS
                conn.setRequestProperty("Authorization",
                        "Bearer " + token);
                conn.setRequestProperty("Content-Type",
                        "application/json");
                conn.setRequestProperty("Accept",
                        "application/json, text/plain, /");
                conn.setRequestProperty("Origin",
                        "https://partner.pigz.com.br");
                conn.setRequestProperty("Referer",
                        "https://partner.pigz.com.br/");
                conn.setRequestProperty("User-Agent",
                        "Pigz-Internal-Automation/1.0 (Monitoramento; backend@pigz.com.br)");

                int responseCode = conn.getResponseCode();

                if (responseCode == 200) {

                    InputStream is = conn.getInputStream();
                    FileOutputStream fos =
                            new FileOutputStream(destinationField.getText());

                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    while ((bytesRead = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }

                    fos.close();
                    is.close();

                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(this,
                                    "Relatório salvo com sucesso!")
                    );

                } else {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(this,
                                    "Erro HTTP: " + responseCode)
                    );
                }

                conn.disconnect();

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this,
                                "Erro: " + ex.getMessage())
                );
            } finally {
                SwingUtilities.invokeLater(() ->
                        progressBar.setIndeterminate(false)
                );
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new PigzReportApp().setVisible(true)
        );
    }
}