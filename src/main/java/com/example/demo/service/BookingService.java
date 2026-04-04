package com.example.demo.service;

import com.example.demo.model.Booking;
import com.example.demo.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
<<<<<<< HEAD

import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.*;
=======
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb

@Service
public class BookingService {

    @Autowired
    private BookingRepository repository;

<<<<<<< HEAD
    private List<String> logs = Collections.synchronizedList(new ArrayList<>());

    private String[] otherServers = {
            "https://hotel-booking-system-new.onrender.com",
=======
    private List<String> logs = new ArrayList<>();
    private String[] otherServers = {
            "https://dien-toan-lan-hai.onrender.com",
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
            "https://dientoanck.onrender.com",
            "https://demo2-75m2.onrender.com"
    };

    private ConcurrentHashMap<String, Boolean> serverStatus = new ConcurrentHashMap<>();
<<<<<<< HEAD

    private ExecutorService executor = Executors.newFixedThreadPool(5);

=======
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
    private int clock = 0;

    public BookingService() {
        for (String url : otherServers) {
            serverStatus.put(url, true);
        }
    }

<<<<<<< HEAD
    // ================= LAMPORT =================
    private synchronized int tick() {
        return ++clock;
    }

    private synchronized void updateClock(int received) {
        clock = Math.max(clock, received) + 1;
    }
=======
    private synchronized int tick() { return ++clock; }
    private synchronized void updateClock(int received) { clock = Math.max(clock, received) + 1; }
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb

    private String log(String type, String message) {
        String time = LocalTime.now().withNano(0).toString();
        return "[" + time + "] [L=" + clock + "] [" + type + "] " + message;
    }

<<<<<<< HEAD
    // ================= MAIN =================
    public void book(Booking b, String serverId) {
        tick();
        logs.add(log("CLIENT", "Nhận request: " + b.getName()));
        b.setLamportTime(clock);

        CompletableFuture.runAsync(() -> {

            RestTemplate rt = createRestTemplate();
            List<String> okServers = Collections.synchronizedList(new ArrayList<>());

            // ===== PHASE 1: PREPARE (SONG SONG) =====
            List<CompletableFuture<Void>> futures = new ArrayList<>();

            for (String url : otherServers) {
                futures.add(CompletableFuture.runAsync(() -> {
                    try {
                        tick();
                        logs.add(log("4PC", "PREPARE → " + url));

                        Boolean res = rt.postForObject(url + "/api/prepare", b, Boolean.class);

                        if (Boolean.TRUE.equals(res)) {
                            okServers.add(url);
                            logs.add(log("4PC", "VOTE OK từ " + url));
                        }

                    } catch (Exception e) {
                        logs.add(log("ERROR", "PREPARE fail: " + url));
                    }
                }, executor));
            }

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            int threshold = (otherServers.length / 2) + 1;
            if (okServers.size() < threshold) {
                logs.add(log("4PC", "ABORT: Không đủ quorum"));
                sendAbort(rt, okServers, b);
                return;
            }

            logs.add(log("4PC", "QUORUM OK → PRE-COMMIT"));

            // ===== PHASE 2: PRE-COMMIT =====
            List<String> preAckServers = Collections.synchronizedList(new ArrayList<>());
            List<CompletableFuture<Void>> preFutures = new ArrayList<>();

            for (String url : okServers) {
                preFutures.add(CompletableFuture.runAsync(() -> {
                    try {
                        tick();
                        logs.add(log("4PC", "PRE-COMMIT → " + url));

                        String res = rt.postForObject(url + "/api/pre-commit", b, String.class);

                        if ("PRE_ACK".equals(res)) {
                            preAckServers.add(url);
                            logs.add(log("4PC", "PRE_ACK từ " + url));
                        }

                    } catch (Exception e) {
                        logs.add(log("ERROR", "PRE-COMMIT fail: " + url));
                    }
                }, executor));
            }

            CompletableFuture.allOf(preFutures.toArray(new CompletableFuture[0])).join();

            // ===== RETRY =====
            if (preAckServers.size() < threshold) {
                logs.add(log("4PC", "Retry PRE-COMMIT..."));
                sleep(2000);

                List<CompletableFuture<Void>> retryFutures = new ArrayList<>();

                for (String url : okServers) {
                    if (!preAckServers.contains(url)) {
                        retryFutures.add(CompletableFuture.runAsync(() -> {
                            try {
                                String res = rt.postForObject(url + "/api/pre-commit", b, String.class);

                                if ("PRE_ACK".equals(res)) {
                                    preAckServers.add(url);
                                    logs.add(log("4PC", "PRE_ACK (retry) từ " + url));
                                }

                            } catch (Exception e) {
                                logs.add(log("ERROR", "Retry fail: " + url));
                            }
                        }, executor));
                    }
                }

                CompletableFuture.allOf(retryFutures.toArray(new CompletableFuture[0])).join();
            }

            // ===== DECISION =====
            if (preAckServers.size() >= threshold) {

                tick();
                logs.add(log("4PC", "ĐỦ PRE_ACK → COMMIT"));

                repository.save(b);
                logs.add(log("DATABASE", "COMMIT local OK"));

                List<CompletableFuture<Void>> commitFutures = new ArrayList<>();

                for (String url : preAckServers) {
                    commitFutures.add(CompletableFuture.runAsync(() -> {
                        try {
                            rt.postForObject(url + "/api/commit", b, String.class);
                            logs.add(log("4PC", "COMMIT → " + url));
                        } catch (Exception e) {
                            logs.add(log("ERROR", "COMMIT fail: " + url));
                        }
                    }, executor));
                }

                CompletableFuture.allOf(commitFutures.toArray(new CompletableFuture[0])).join();

            } else {
                logs.add(log("4PC", "TIMEOUT → ABORT"));
                sendAbort(rt, okServers, b);
            }

        }, executor);
=======
    public void book(Booking b, String serverId) {
        tick();
        logs.add(log("CLIENT", "Nhận request đặt phòng: " + b.getName()));
        b.setLamportTime(clock);

        CompletableFuture.runAsync(() -> {
            RestTemplate restTemplate = createRestTemplate();
            List<String> okServers = new ArrayList<>();

            // ===== PHA 1: PREPARE (VOTING) =====
            for (String url : otherServers) {
                boolean success = false;
                int retryCount = 0;
                int maxRetries = 2;

                while (!success && retryCount <= maxRetries) {
                    try {
                        tick();
                        if(retryCount > 0) logs.add(log("4PC", "Thử lại lần " + retryCount + " tới " + url));
                        else logs.add(log("4PC", "Gửi PREPARE tới " + url));

                        Boolean res = restTemplate.postForObject(url + "/api/prepare", b, Boolean.class);

                        if (Boolean.TRUE.equals(res)) {
                            okServers.add(url);
                            serverStatus.put(url, true);
                            logs.add(log("4PC", "VOTE OK từ " + url));
                            success = true;
                        } else {
                            logs.add(log("4PC", "VOTE FAIL từ " + url));
                            success = true; 
                        }
                    } catch (Exception e) {
                        retryCount++;
                        if (retryCount > maxRetries) {
                            serverStatus.put(url, false);
                            logs.add(log("ERROR", "Server DOWN sau " + maxRetries + " lần thử: " + url));
                            success = true; 
                        }
                    }
                }
            }

            // ===== QUYẾT ĐỊNH THEO QUORUM =====
            int threshold = (otherServers.length / 2); 

            if (okServers.size() >= threshold) {
                tick();
                logs.add(log("4PC", "QUORUM ĐẠT (" + okServers.size() + "/" + otherServers.length + ") → TIẾN TỚI PRE-COMMIT"));

                // ===== PHA 2: PRE-COMMIT (Tạm lưu/Chuẩn bị ghi) =====
                List<String> preAckServers = new ArrayList<>();
                for (String url : okServers) {
                    try {
                        tick();
                        logs.add(log("4PC", "Gửi lệnh PRE-COMMIT tới " + url));
                        // Gọi endpoint mới /api/pre-commit
                        String res = restTemplate.postForObject(url + "/api/pre-commit", b, String.class);
                        if ("PRE_ACK".equals(res)) {
                            preAckServers.add(url);
                            logs.add(log("4PC", "Nhận PRE_ACK từ " + url));
                        }
                    } catch (Exception e) {
                        logs.add(log("ERROR", "Lỗi gửi PRE-COMMIT tới " + url));
                    }
                }

                // Đảm bảo đa số đã nhận được lệnh lưu tạm mới sang Pha 3
                if (preAckServers.size() >= threshold) {
                    
                    // ===== PHA 3: COMMIT CHÍNH THỨC =====
                    tick();
                    logs.add(log("4PC", "ĐỦ XÁC NHẬN TẠM LƯU → GỬI COMMIT CUỐI CÙNG"));

                    // Commit local
                    repository.save(b);
                    logs.add(log("DATABASE", "Đã COMMIT local"));

                    // Gửi Commit tới các server
                    for (String url : preAckServers) {
                        try {
                            restTemplate.postForObject(url + "/api/commit", b, String.class);
                            // ===== PHA 4: ACK (Xác nhận hoàn tất) =====
                            logs.add(log("4PC", "Nhận ACK hoàn tất từ " + url));
                        } catch (Exception e) {
                            logs.add(log("ERROR", "Không thể gửi COMMIT tới " + url));
                        }
                    }
                } else {
                    logs.add(log("4PC", "ABORT: Không đủ xác nhận PRE-COMMIT"));
                    sendAbort(restTemplate, okServers, b);
                }

            } else {
                tick();
                logs.add(log("4PC", "ABORT: Quorum fail (Không đủ server OK)"));
                sendAbort(restTemplate, okServers, b);
            }
        });
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
    }

    private void sendAbort(RestTemplate rt, List<String> servers, Booking b) {
        for (String url : servers) {
<<<<<<< HEAD
            try {
                rt.postForObject(url + "/api/abort", b, String.class);
            } catch (Exception ignored) {
            }
        }
    }

    private void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (Exception ignored) {
        }
    }

    private RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(3000);
        f.setReadTimeout(3000);
        return new RestTemplate(f);
    }

    // ================= PARTICIPANT =================
    public boolean prepare(Booking b) {
        updateClock(b.getLamportTime());
        logs.add(log("4PC", "Nhận PREPARE"));
        return true;
    }

    public String preCommit(Booking b) {
        updateClock(b.getLamportTime());
        logs.add(log("4PC", "Nhận PRE-COMMIT → log tạm"));
=======
            try { rt.postForObject(url + "/api/abort", b, String.class); } catch (Exception e) {}
        }
    }

    // --- CÁC ENDPOINT CHO SERVER THÀNH VIÊN ---

    public boolean prepare(Booking b) {
        updateClock(b.getLamportTime());
        logs.add(log("4PC", "Nhận PREPARE (Pha 1)"));
        return true;
    }

    // API MỚI CHO 4PC
    public String preCommit(Booking b) {
        updateClock(b.getLamportTime());
        logs.add(log("4PC", "Nhận PRE-COMMIT (Pha 2): Đã lưu tạm thời vào Log"));
        // Ở đây bạn có thể lưu b vào một bảng tạm hoặc File log để phục hồi sau này
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
        return "PRE_ACK";
    }

    public void commit(Booking b) {
        updateClock(b.getLamportTime());
<<<<<<< HEAD
        repository.save(b);
        logs.add(log("4PC", "COMMIT thành công"));
    }

    // ================= GET =================
    public List<String> getLogs() {
        return logs;
    }

    public ConcurrentHashMap<String, Boolean> getServerStatus() {
        return serverStatus;
    }
}

=======
        logs.add(log("4PC", "Nhận COMMIT (Pha 3): Ghi vĩnh viễn vào DB"));
        repository.save(b);
        tick();
        logs.add(log("DATABASE", "Đã COMMIT thành công"));
    }

    private RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(3000);
        return new RestTemplate(factory);
    }

    public List<String> getLogs() { return logs; }
    public ConcurrentHashMap<String, Boolean> getServerStatus() { return serverStatus; }
}
>>>>>>> 3b291847d783b39b98aea54d77ac9820dbfc83eb
