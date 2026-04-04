package com.example.demo.controller;

import com.example.demo.model.Booking;
import com.example.demo.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
<<<<<<< HEAD
=======
import org.springframework.http.ResponseEntity;
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService service;

    @Value("${server.id}")
    private String serverId;

<<<<<<< HEAD
    // ================= CLIENT =================
=======
    // ✅ BOOK (2PC)
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
    @PostMapping("/book")
    public String book(@RequestBody Booking b) {
        System.out.println("Nhận request /book: " + b.getName());
        service.book(b, serverId);
        return "Booking thành công!";
    }

<<<<<<< HEAD
    // ================= PHASE 1 =================
=======
    // ✅ PREPARE (Phase 1)
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
    @PostMapping("/prepare")
    public boolean prepare(@RequestBody Booking b) {
        return service.prepare(b);
    }
<<<<<<< HEAD

    // ================= PHASE 2 =================
    @PostMapping("/pre-commit")
    public String preCommit(@RequestBody Booking b) {
        return service.preCommit(b);
    }

    // ================= PHASE 3 =================
=======
@PostMapping("/api/pre-commit")
public ResponseEntity<String> preCommit(@RequestBody Booking booking) {
    return ResponseEntity.ok("PRE_ACK"); // Phải trả về đúng chữ này
}
    // ✅ COMMIT (Phase 2)
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
    @PostMapping("/commit")
    public String commit(@RequestBody Booking b) {
        service.commit(b);
        return "COMMIT OK";
    }

<<<<<<< HEAD
    // ================= ABORT =================
    @PostMapping("/abort")
    public String abort(@RequestBody Booking b) {
        return "ABORT OK";
    }

    // ================= LOG =================
=======
    // ✅ LOG
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
    @GetMapping("/log")
    public List<String> logs() {
        return service.getLogs();
    }

<<<<<<< HEAD
    // ================= STATUS =================
=======
    // ✅ STATUS
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
    @GetMapping("/status")
    public Object status() {
        return service.getServerStatus();
    }
<<<<<<< HEAD
}

=======
}
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
