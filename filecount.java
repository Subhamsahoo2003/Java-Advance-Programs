import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class MultiThreadedWordCount {

    private static final ConcurrentHashMap<String, AtomicInteger> wordCounts = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        File folder = new File("input_files"); // Folder containing text files
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));

        if (files == null || files.length == 0) {
            System.out.println("No text files found in the directory.");
            return;
        }

        ExecutorService executor = Executors.newFixedThreadPool(4); // Pool size as needed

        for (File file : files) {
            executor.submit(() -> processFile(file));
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        wordCounts.forEach((word, count) -> 
            System.out.println(word + ": " + count.get())
        );
    }

    private static void processFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] words = line.toLowerCase().split("\\W+");
                for (String word : words) {
                    if (!word.isEmpty()) {
                        wordCounts.computeIfAbsent(word, k -> new AtomicInteger()).incrementAndGet();
                    }
                }
            }
            System.out.println("Processed file: " + file.getName());
        } catch (IOException e) {
            System.err.println("Error processing file " + file.getName() + ": " + e.getMessage());
        }
    }
}
