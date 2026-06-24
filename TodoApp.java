import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TodoApp {
    private static ArrayList<Task> tasks = new ArrayList<>();
    private static final String FILE_NAME = "tasks.txt";
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadTasks();
        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║   Todo List Uygulamasına Hoşgeldiniz   ║");
        System.out.println("╚════════════════════════════════════╝\n");

        boolean running = true;
        while (running) {
            showMenu();
            int choice = getIntInput("Seçiminiz: ");

            switch (choice) {
                case 1:
                    addTask();
                    break;
                case 2:
                    listTasks();
                    break;
                case 3:
                    completeTask();
                    break;
                case 4:
                    deleteTask();
                    break;
                case 5:
                    saveTasks();
                    System.out.println("\n✓ Görevler kaydedildi. Görüşmek üzere!");
                    running = false;
                    break;
                default:
                    System.out.println("\n✗ Geçersiz seçim! Lütfen 1-5 arası bir sayı girin.");
            }
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n─────────────────────────────────");
        System.out.println("1. Yeni Görev Ekle");
        System.out.println("2. Görevleri Listele");
        System.out.println("3. Görevi Tamamla");
        System.out.println("4. Görev Sil");
        System.out.println("5. Kaydet ve Çık");
        System.out.println("─────────────────────────────────");
    }

    private static void addTask() {
        System.out.print("\nGörev başlığı: ");
        scanner.nextLine(); // Buffer temizleme
        String title = scanner.nextLine();

        System.out.print("Açıklama (opsiyonel): ");
        String description = scanner.nextLine();

        System.out.print("Öncelik (1-Düşük, 2-Orta, 3-Yüksek): ");
        int priority = getIntInput("");

        Task task = new Task(title, description, priority);
        tasks.add(task);

        System.out.println("\n✓ Görev eklendi!");
    }

    private static void listTasks() {
        if (tasks.isEmpty()) {
            System.out.println("\n✗ Henüz hiç görev eklenmemiş.");
            return;
        }

        System.out.println("\n╔════════════════════════════════════════════════════════╗");
        System.out.println("║                    GÖREV LİSTESİ                       ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");

        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            String status = task.isCompleted() ? "✓" : "○";
            String priorityStr = getPriorityString(task.getPriority());

            System.out.printf("\n%d. [%s] %s %s\n",
                i + 1, status, task.getTitle(), priorityStr);

            if (!task.getDescription().isEmpty()) {
                System.out.println("   → " + task.getDescription());
            }
            System.out.println("   Oluşturulma: " + task.getCreatedAt());
        }
        System.out.println();
    }

    private static void completeTask() {
        listTasks();
        if (tasks.isEmpty()) return;

        int index = getIntInput("\nTamamlanacak görev numarası: ") - 1;

        if (index >= 0 && index < tasks.size()) {
            tasks.get(index).setCompleted(true);
            System.out.println("\n✓ Görev tamamlandı olarak işaretlendi!");
        } else {
            System.out.println("\n✗ Geçersiz görev numarası!");
        }
    }

    private static void deleteTask() {
        listTasks();
        if (tasks.isEmpty()) return;

        int index = getIntInput("\nSilinecek görev numarası: ") - 1;

        if (index >= 0 && index < tasks.size()) {
            String title = tasks.get(index).getTitle();
            tasks.remove(index);
            System.out.println("\n✓ '" + title + "' görevi silindi!");
        } else {
            System.out.println("\n✗ Geçersiz görev numarası!");
        }
    }

    private static void saveTasks() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Task task : tasks) {
                writer.println(task.toFileString());
            }
        } catch (IOException e) {
            System.out.println("✗ Kayıt hatası: " + e.getMessage());
        }
    }

    private static void loadTasks() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Task task = Task.fromFileString(line);
                if (task != null) {
                    tasks.add(task);
                }
            }
        } catch (IOException e) {
            System.out.println("✗ Yükleme hatası: " + e.getMessage());
        }
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Lütfen geçerli bir sayı girin: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static String getPriorityString(int priority) {
        switch (priority) {
            case 1: return "[Düşük]";
            case 2: return "[Orta]";
            case 3: return "[⚠ Yüksek]";
            default: return "";
        }
    }
}

class Task {
    private String title;
    private String description;
    private int priority;
    private boolean completed;
    private String createdAt;

    public Task(String title, String description, int priority) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.completed = false;
        this.createdAt = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        );
    }

    // Getters and Setters
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public String getCreatedAt() { return createdAt; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String toFileString() {
        return String.join("|",
            title,
            description,
            String.valueOf(priority),
            String.valueOf(completed),
            createdAt
        );
    }

    public static Task fromFileString(String line) {
        try {
            String[] parts = line.split("\\|");
            Task task = new Task(parts[0], parts[1], Integer.parseInt(parts[2]));
            task.completed = Boolean.parseBoolean(parts[3]);
            task.createdAt = parts[4];
            return task;
        } catch (Exception e) {
            return null;
        }
    }
}
