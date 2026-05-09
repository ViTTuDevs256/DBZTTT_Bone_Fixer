import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.util.List;

public class HexCorrectorApp extends JFrame {

    private final JTextArea logArea = new JTextArea();

    private final JLabel fileLabel =
            new JLabel("Arrastra un archivo aquí", SwingConstants.CENTER);

    private final JButton processButton =
            new JButton("Procesar");

    private final JButton saveButton =
            new JButton("Guardar");

    private final JButton saveAsButton =
            new JButton("Guardar Como");

    private final HexFileProcessor processor =
            new HexFileProcessor();

    public HexCorrectorApp() {

        setTitle("DBZ TTT Bone Fixer by ViTTu");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {

        setLayout(new BorderLayout());

        fileLabel.setPreferredSize(new Dimension(600, 120));
        fileLabel.setBorder(new LineBorder(Color.GRAY, 2));
        fileLabel.setFont(new Font("Arial", Font.BOLD, 18));

        add(fileLabel, BorderLayout.NORTH);

        logArea.setEditable(false);

        JScrollPane scrollPane =
                new JScrollPane(logArea);

        add(scrollPane, BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        processButton.setEnabled(false);
        saveButton.setEnabled(false);
        saveAsButton.setEnabled(false);

        buttons.add(processButton);
        buttons.add(saveButton);
        buttons.add(saveAsButton);

        add(buttons, BorderLayout.SOUTH);

        setupDragAndDrop();
        setupActions();
    }

    private void setupDragAndDrop() {

        fileLabel.setTransferHandler(new TransferHandler() {

            @Override
            public boolean canImport(TransferSupport support) {

                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            public boolean importData(TransferSupport support) {

                try {

                    List<File> files =
                            (List<File>) support.getTransferable()
                                    .getTransferData(DataFlavor.javaFileListFlavor);

                    if (files.isEmpty()) {
                        return false;
                    }

                    File file = files.get(0);

                    processor.loadFile(file);

                    fileLabel.setText(file.getName());

                    log("Archivo cargado correctamente.");
					log("Partes detectadas: " + processor.getPartCount());
					log("");

					for (int i = 0; i < processor.getParts().size(); i++) {

						PartEntry part = processor.getParts().get(i);

						log("Parte "
								+ (i + 1)
								+ " -> Offset: 0x"
								+ Integer.toHexString(part.getOffset()).toUpperCase());
					}

					log("");

                    processButton.setEnabled(true);

                    return true;

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            null,
                            ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    log("ERROR: " + ex.getMessage());

                    return false;
                }
            }
        });
    }

    private void setupActions() {

        processButton.addActionListener(e -> {

            try {

                processor.processParts();

                log("Proceso completado.");
				log("");

				for (int i = 0; i < processor.getParts().size(); i++) {

					PartEntry part = processor.getParts().get(i);

					log("Parte "
							+ (i + 1)
							+ " -> "
							+ part.getModifications()
							+ " modificaciones");
				}

				log("");
				log("TOTAL modificaciones: "
						+ processor.getModifications());

				log("");
				log("=== LINEAS MODIFICADAS ===");

				for (String line : processor.getModificationLogs()) {

					log(line);
				}

                saveButton.setEnabled(true);
                saveAsButton.setEnabled(true);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        null,
                        ex.getMessage()
                );
            }
        });

        saveButton.addActionListener(e -> {

            try {

                processor.save();

                log("Archivo guardado.");
                log("Backup creado automáticamente.");
				JOptionPane.showMessageDialog(
						null,
						"Archivo guardado correctamente."
				);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        null,
                        ex.getMessage()
                );
            }
        });

        saveAsButton.addActionListener(e -> {

            JFileChooser chooser =
                    new JFileChooser();

            if (chooser.showSaveDialog(null)
                    == JFileChooser.APPROVE_OPTION) {

                try {

                    processor.saveAs(
                            chooser.getSelectedFile()
                    );

                    log("Archivo guardado como nuevo.");
					JOptionPane.showMessageDialog(
							null,
							"Archivo guardado correctamente."
					);

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            null,
                            ex.getMessage()
                    );
                }
            }
        });
    }

    private void log(String text) {

        logArea.append(text + "\n");
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new HexCorrectorApp().setVisible(true);
        });
    }
}