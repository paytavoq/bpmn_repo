package com.example.bpmnrepository.controller;

import com.example.bpmnrepository.entity.Abteilung;
import com.example.bpmnrepository.entity.Amt;
import com.example.bpmnrepository.entity.BpmnDocument;
import com.example.bpmnrepository.entity.Dezernat;
import com.example.bpmnrepository.entity.Sachgebiet;
import com.example.bpmnrepository.repository.AbteilungRepository;
import com.example.bpmnrepository.repository.AmtRepository;
import com.example.bpmnrepository.repository.DezernatRepository;
import com.example.bpmnrepository.repository.SachgebietRepository;
import com.example.bpmnrepository.service.BpmnService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
public class WebController {

    private final DezernatRepository dezernatRepository;
    private final AmtRepository amtRepository;
    private final AbteilungRepository abteilungRepository;
    private final SachgebietRepository sachgebietRepository;
    private final BpmnService bpmnService;

    // Konstruktor mit ALLEN benötigten Repositories
    public WebController(DezernatRepository dezernatRepository,
                         AmtRepository amtRepository,
                         AbteilungRepository abteilungRepository,
                         SachgebietRepository sachgebietRepository,
                         BpmnService bpmnService) {
        this.dezernatRepository = dezernatRepository;
        this.amtRepository = amtRepository;
        this.abteilungRepository = abteilungRepository;
        this.sachgebietRepository = sachgebietRepository;
        this.bpmnService = bpmnService;
    }

    // ==========================================
    // 1. PUBLIC VIEWS & DOWNLOADS
    // ==========================================

    @GetMapping({"/", "/public"})
    public String publicView(@RequestParam(required = false) Long abteilungId,
                             @RequestParam(required = false) Long sachgebietId,
                             @RequestParam(required = false) String search,
                             Model model) {
        model.addAttribute("dezernatList", dezernatRepository.findAll());
        model.addAttribute("documents", bpmnService.search(abteilungId, sachgebietId, search));
        model.addAttribute("selectedAbteilungId", abteilungId);
        model.addAttribute("selectedSachgebietId", sachgebietId);
        model.addAttribute("searchQuery", search);
        return "public";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/public/download/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) {
        BpmnDocument doc = bpmnService.getDocument(id);
        try {
            Path path = Paths.get(doc.getFilePath());
            byte[] fileBytes = Files.readAllBytes(path);

            MediaType contentType = doc.getContentType() != null
                    ? MediaType.parseMediaType(doc.getContentType())
                    : MediaType.APPLICATION_XML;

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFilename() + "\"")
                    .contentType(contentType)
                    .body(fileBytes);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/public/api/find-by-key")
    @ResponseBody
    public ResponseEntity<Long> findDocumentByKey(@RequestParam String key) {
        List<BpmnDocument> docs = bpmnService.search(null, null, key);
        if (!docs.isEmpty()) {
            return ResponseEntity.ok(docs.get(0).getId());
        }
        return ResponseEntity.notFound().build();
    }

    // Endpunkt für das Laden von Call Activities
    @GetMapping("/public/by-called-element/{calledElement}")
    @ResponseBody
    public ResponseEntity<Long> getDocumentIdByCalledElement(@PathVariable String calledElement) {
        List<BpmnDocument> docs = bpmnService.search(null, null, calledElement);
        if (!docs.isEmpty()) {
            return ResponseEntity.ok(docs.get(0).getId());
        }
        return ResponseEntity.notFound().build();
    }

    // ==========================================
    // 2. ADMIN DASHBOARD & BPMN MANAGEMENT
    // ==========================================

    @GetMapping("/admin")
    public String adminView(@RequestParam(required = false) Long abteilungId,
                            @RequestParam(required = false) Long sachgebietId,
                            Model model) {
        model.addAttribute("dezernatList", dezernatRepository.findAll());
        model.addAttribute("selectedAbteilungId", abteilungId);
        model.addAttribute("selectedSachgebietId", sachgebietId);
        model.addAttribute("documents", bpmnService.search(abteilungId, sachgebietId, null));
        return "admin";
    }

    @PostMapping("/admin/upload")
    public String handleFileUpload(@RequestParam(value = "abteilungId", required = false) Long abteilungId,
                                   @RequestParam(value = "sachgebietId", required = false) Long sachgebietId,
                                   @RequestParam("files") MultipartFile[] files,
                                   @RequestParam("description") String description) throws IOException {
        bpmnService.saveFiles(abteilungId, sachgebietId, files, description);

        StringBuilder redirectUrl = new StringBuilder("redirect:/admin?");
        if (sachgebietId != null) {
            redirectUrl.append("sachgebietId=").append(sachgebietId);
        } else if (abteilungId != null) {
            redirectUrl.append("abteilungId=").append(abteilungId);
        }
        return redirectUrl.toString();
    }

    @PostMapping("/admin/delete/{id}")
    public String deleteDocument(@PathVariable Long id,
                                 @RequestParam(required = false) Long abteilungId,
                                 @RequestParam(required = false) Long sachgebietId) {
        bpmnService.deleteDocument(id);

        StringBuilder redirectUrl = new StringBuilder("redirect:/admin?");
        if (sachgebietId != null) {
            redirectUrl.append("sachgebietId=").append(sachgebietId);
        } else if (abteilungId != null) {
            redirectUrl.append("abteilungId=").append(abteilungId);
        }
        return redirectUrl.toString();
    }

    // ==========================================
    // 3. ORGANISATIONSSTRUKTUR MANAGEMENT (CRUD)
    // ==========================================

    // --- DEZERNAT ---
    @PostMapping("/admin/org/dezernat/create")
    public String createDezernat(@RequestParam String name, @RequestParam(required = false) String description) {
        Dezernat dezernat = new Dezernat();
        dezernat.setName(name);
        dezernat.setDescription(description);
        dezernatRepository.save(dezernat);
        return "redirect:/admin";
    }

    @PostMapping("/admin/org/dezernat/update")
    public String updateDezernat(@RequestParam Long id, @RequestParam String name, @RequestParam(required = false) String description) {
        Dezernat dezernat = dezernatRepository.findById(id).orElseThrow();
        dezernat.setName(name);
        dezernat.setDescription(description);
        dezernatRepository.save(dezernat);
        return "redirect:/admin";
    }

    @PostMapping("/admin/org/dezernat/delete/{id}")
    public String deleteDezernat(@PathVariable Long id) {
        dezernatRepository.deleteById(id);
        return "redirect:/admin";
    }

    // --- AMT ---
    @PostMapping("/admin/org/amt/create")
    public String createAmt(@RequestParam Long dezernatId, @RequestParam String name) {
        Dezernat dezernat = dezernatRepository.findById(dezernatId).orElseThrow();
        Amt amt = new Amt();
        amt.setName(name);
        amt.setDezernat(dezernat);
        amtRepository.save(amt);
        return "redirect:/admin";
    }

    @PostMapping("/admin/org/amt/update")
    public String updateAmt(@RequestParam Long id, @RequestParam String name) {
        Amt amt = amtRepository.findById(id).orElseThrow();
        amt.setName(name);
        amtRepository.save(amt);
        return "redirect:/admin";
    }

    @PostMapping("/admin/org/amt/delete/{id}")
    public String deleteAmt(@PathVariable Long id) {
        amtRepository.deleteById(id);
        return "redirect:/admin";
    }

    // --- ABTEILUNG ---
    @PostMapping("/admin/org/abteilung/create")
    public String createAbteilung(@RequestParam Long amtId, @RequestParam String name) {
        Amt amt = amtRepository.findById(amtId).orElseThrow();
        Abteilung abteilung = new Abteilung();
        abteilung.setName(name);
        abteilung.setAmt(amt);
        abteilungRepository.save(abteilung);
        return "redirect:/admin";
    }

    @PostMapping("/admin/org/abteilung/update")
    public String updateAbteilung(@RequestParam Long id, @RequestParam String name) {
        Abteilung abteilung = abteilungRepository.findById(id).orElseThrow();
        abteilung.setName(name);
        abteilungRepository.save(abteilung);
        return "redirect:/admin";
    }

    @PostMapping("/admin/org/abteilung/delete/{id}")
    public String deleteAbteilung(@PathVariable Long id) {
        abteilungRepository.deleteById(id);
        return "redirect:/admin";
    }

    // --- SACHGEBIET ---
    @PostMapping("/admin/org/sachgebiet/create")
    public String createSachgebiet(@RequestParam Long abteilungId, @RequestParam String name) {
        Abteilung abteilung = abteilungRepository.findById(abteilungId).orElseThrow();
        Sachgebiet sachgebiet = new Sachgebiet();
        sachgebiet.setName(name);
        sachgebiet.setAbteilung(abteilung);
        sachgebietRepository.save(sachgebiet);
        return "redirect:/admin";
    }

    @PostMapping("/admin/org/sachgebiet/update")
    public String updateSachgebiet(@RequestParam Long id, @RequestParam String name) {
        Sachgebiet sachgebiet = sachgebietRepository.findById(id).orElseThrow();
        sachgebiet.setName(name);
        sachgebietRepository.save(sachgebiet);
        return "redirect:/admin";
    }

    @PostMapping("/admin/org/sachgebiet/delete/{id}")
    public String deleteSachgebiet(@PathVariable Long id) {
        sachgebietRepository.deleteById(id);
        return "redirect:/admin";
    }
}