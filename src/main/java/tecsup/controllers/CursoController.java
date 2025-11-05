package tecsup.controllers;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tecsup.domain.entities.Curso;
import tecsup.services.CursoService;

import jakarta.validation.Valid;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Controller
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService service;

    public CursoController(CursoService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("lista", service.listar());
        return "listar";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("curso", new Curso());
        return "editar";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return service.buscarPorId(id)
                .map(c -> { model.addAttribute("curso", c); return "editar"; })
                .orElseGet(() -> { ra.addFlashAttribute("error", "Curso no encontrado"); return "redirect:/cursos"; });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("curso") Curso curso, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "editar";
        }
        service.guardar(curso);
        ra.addFlashAttribute("msg", "Curso guardado correctamente");
        return "redirect:/cursos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        service.eliminar(id);
        ra.addFlashAttribute("msg", "Curso eliminado");
        return "redirect:/cursos";
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf() throws Exception {
        List<Curso> cursos = service.listar();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, baos);
        document.open();
        document.add(new Paragraph("Lista de Cursos"));

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.addCell(new PdfPCell(new Phrase("id")));
        table.addCell(new PdfPCell(new Phrase("nombre")));
        table.addCell(new PdfPCell(new Phrase("creditos")));
        for (Curso c : cursos) {
            table.addCell(String.valueOf(c.getId()));
            table.addCell(c.getNombre());
            table.addCell(String.valueOf(c.getCreditos()));
        }
        document.add(table);
        document.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=curso_ver.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(baos.toByteArray());
    }

    @GetMapping("/export/xls")
    public ResponseEntity<byte[]> exportXls() throws Exception {
        List<Curso> cursos = service.listar();

        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Lista de cursos");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("id");
            header.createCell(1).setCellValue("nombre");
            header.createCell(2).setCellValue("creditos");

            int r = 1;
            for (Curso c : cursos) {
                Row row = sheet.createRow(r++);
                row.createCell(0).setCellValue(c.getId());
                row.createCell(1).setCellValue(c.getNombre());
                Cell cell2 = row.createCell(2);
                cell2.setCellValue(c.getCreditos());
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            sheet.autoSizeColumn(2);

            wb.write(baos);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=curso_ver.xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(baos.toByteArray());
        }
    }
}