package com.manucci;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

public class GeneradorPDF {

    public void crearTicket(Vehiculo vehiculo) {
        // Configuramos un tamaño de página pequeño, tipo ticket de impresora térmica
        Document documento = new Document(PageSize.B7); 
        
        try {
            // El archivo se guardará en la carpeta principal del proyecto
            String nombreArchivo = "Ticket_" + vehiculo.getPlaca() + ".pdf";
            PdfWriter.getInstance(documento, new FileOutputStream(nombreArchivo));
            documento.open();

            // Tipografías
            Font fuenteTitulo = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            Font fuenteNormal = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
            Font fuenteNegrita = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);

            // Cabecera del negocio
            Paragraph titulo = new Paragraph("COCHERA MANUCCI", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(titulo);

            Paragraph direccion = new Paragraph("Santa María, Trujillo, Perú", fuenteNormal);
            direccion.setAlignment(Element.ALIGN_CENTER);
            documento.add(direccion);
            
            documento.add(new Paragraph("-----------------------------------------", fuenteNormal));
            
            // Datos del vehículo y tiempos
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            documento.add(new Paragraph("Placa: " + vehiculo.getPlaca(), fuenteNegrita));
            documento.add(new Paragraph("Entrada: " + vehiculo.getHoraEntrada().format(formato), fuenteNormal));
            documento.add(new Paragraph("Salida:  " + vehiculo.getHoraSalida().format(formato), fuenteNormal));
            
            documento.add(new Paragraph("-----------------------------------------", fuenteNormal));
            
            // Total a cobrar
            Paragraph total = new Paragraph("TOTAL A PAGAR: S/ " + String.format("%.2f", vehiculo.getMontoPagar()), fuenteTitulo);
            total.setAlignment(Element.ALIGN_CENTER);
            documento.add(total);

            documento.close();
            // --- NUEVO: ABRIR EL PDF AUTOMÁTICAMENTE ---
            try {
                java.io.File archivoPDF = new java.io.File(nombreArchivo);
                if (archivoPDF.exists() && java.awt.Desktop.isDesktopSupported()) {
                    java.awt.Desktop.getDesktop().open(archivoPDF);
                }
            } catch (Exception ex) {
                System.out.println("No se pudo abrir el PDF: " + ex.getMessage());
            }
            // -------------------------------------------
            System.out.println("Ticket PDF generado exitosamente.");

        } catch (Exception e) {
            System.out.println("Error al generar el ticket PDF: " + e.getMessage());
        }
    }
}