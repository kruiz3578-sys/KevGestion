package com.kevgestion.servlet;

import com.kevgestion.facade.GestionClinicaFacade;
import com.kevgestion.model.HistoriaClinica;
import com.kevgestion.model.Paciente;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.awt.Color;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ReportePdfServlet - RF07: genera un PDF con el historial clinico
 * completo de un paciente, buscado por su DNI.
 *
 * Uso: /reporte-pdf?dni=45678912
 */
@WebServlet("/reporte-pdf")
public class ReportePdfServlet extends HttpServlet {

    private final GestionClinicaFacade facade = new GestionClinicaFacade();
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String dni = req.getParameter("dni");
        if (dni == null || dni.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el DNI del paciente.");
            return;
        }

        Paciente paciente = facade.buscarPacientePorDni(dni.trim());
        if (paciente == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "No se encontro un paciente activo con ese DNI.");
            return;
        }

        List<HistoriaClinica> historial = facade.obtenerHistorialDePaciente(paciente.getIdPaciente());

        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "inline; filename=\"historia_clinica_" + dni + ".pdf\"");

        try {
            Document documento = new Document(PageSize.A4, 40, 40, 50, 40);
            PdfWriter.getInstance(documento, resp.getOutputStream());
            documento.open();

            Font fuenteTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(13, 59, 115));
            Font fuenteSubtitulo = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(122, 134, 153));
            Font fuenteSeccion = new Font(Font.HELVETICA, 12, Font.BOLD, new Color(26, 86, 168));
            Font fuenteNormal = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
            Font fuenteEtiqueta = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);

            // Encabezado
            Paragraph titulo = new Paragraph("KevGestion", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(titulo);

            Paragraph subtitulo = new Paragraph("Reporte de Historia Clinica del Paciente", fuenteSubtitulo);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingAfter(20);
            documento.add(subtitulo);

            // Datos del paciente
            documento.add(new Paragraph("Datos del Paciente", fuenteSeccion));
            PdfPTable tablaPaciente = new PdfPTable(2);
            tablaPaciente.setWidthPercentage(100);
            tablaPaciente.setSpacingBefore(8);
            tablaPaciente.setSpacingAfter(18);

            agregarFila(tablaPaciente, "DNI:", paciente.getDni(), fuenteEtiqueta, fuenteNormal);
            agregarFila(tablaPaciente, "Nombre completo:", paciente.getNombreCompleto(), fuenteEtiqueta, fuenteNormal);
            agregarFila(tablaPaciente, "Fecha de nacimiento:", String.valueOf(paciente.getFechaNacimiento()), fuenteEtiqueta, fuenteNormal);
            agregarFila(tablaPaciente, "Sexo:", "M".equals(paciente.getSexo()) ? "Masculino" : "Femenino", fuenteEtiqueta, fuenteNormal);
            agregarFila(tablaPaciente, "Telefono:", paciente.getTelefono() != null ? paciente.getTelefono() : "-", fuenteEtiqueta, fuenteNormal);
            agregarFila(tablaPaciente, "Correo:", paciente.getCorreo() != null ? paciente.getCorreo() : "-", fuenteEtiqueta, fuenteNormal);
            documento.add(tablaPaciente);

            // Historial clinico
            documento.add(new Paragraph("Historial Clinico (" + historial.size() + " registro(s))", fuenteSeccion));
            documento.add(new Paragraph(" ", fuenteNormal));

            if (historial.isEmpty()) {
                documento.add(new Paragraph("Este paciente aun no tiene historias clinicas registradas.", fuenteNormal));
            } else {
                for (HistoriaClinica h : historial) {
                    Paragraph fecha = new Paragraph(
                            h.getFechaAtencion().format(FORMATO_FECHA) + " - Dr(a). " + h.getMedicoResponsable(),
                            fuenteEtiqueta);
                    fecha.setSpacingBefore(10);
                    documento.add(fecha);

                    documento.add(new Paragraph("Motivo de consulta: " + h.getMotivoConsulta(), fuenteNormal));

                    if (h.getDiagnostico() != null) {
                        documento.add(new Paragraph(
                                "Diagnostico: " + h.getDiagnostico().getDescripcion()
                                        + " (CIE-10: " + safe(h.getDiagnostico().getCodigoCie10()) + ")",
                                fuenteNormal));
                    }

                    if (h.getTratamiento() != null) {
                        documento.add(new Paragraph(
                                "Tratamiento: " + h.getTratamiento().getMedicamento()
                                        + " - " + safe(h.getTratamiento().getDosis())
                                        + ", " + safe(h.getTratamiento().getFrecuencia())
                                        + ", " + safe(h.getTratamiento().getDuracion()),
                                fuenteNormal));
                    }

                    if (h.getObservacionesGenerales() != null && !h.getObservacionesGenerales().isBlank()) {
                        documento.add(new Paragraph("Observaciones: " + h.getObservacionesGenerales(), fuenteNormal));
                    }

                    LineSeparator separador = new LineSeparator();
                    separador.setLineColor(new Color(215, 222, 232));
                    documento.add(new Chunk(separador));
                }
            }

            Paragraph pie = new Paragraph("\nGenerado por KevGestion - Sistema de Gestion de Historias Clinicas", fuenteSubtitulo);
            pie.setAlignment(Element.ALIGN_CENTER);
            pie.setSpacingBefore(20);
            documento.add(pie);

            documento.close();

        } catch (DocumentException e) {
            throw new ServletException("Error al generar el PDF: " + e.getMessage(), e);
        }
    }

    private void agregarFila(PdfPTable tabla, String etiqueta, String valor, Font fuenteEtiqueta, Font fuenteNormal) {
        PdfPCell celdaEtiqueta = new PdfPCell(new Phrase(etiqueta, fuenteEtiqueta));
        celdaEtiqueta.setBorder(Rectangle.NO_BORDER);
        celdaEtiqueta.setPaddingBottom(4);
        tabla.addCell(celdaEtiqueta);

        PdfPCell celdaValor = new PdfPCell(new Phrase(valor, fuenteNormal));
        celdaValor.setBorder(Rectangle.NO_BORDER);
        celdaValor.setPaddingBottom(4);
        tabla.addCell(celdaValor);
    }

    private String safe(String valor) {
        return valor != null ? valor : "-";
    }
}
