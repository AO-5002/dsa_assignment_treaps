package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws IOException {
        TreapMap<String,Integer> dict = new TreapMap<>();
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String s;
        while ((s = br.readLine()) != null) {
            if (s.isEmpty()) break;
            dict.increment(s.trim());
        }
        try {
            for (Map.Entry<String,Integer> e : dict) {
                System.out.println(e.getValue() + " " + e.getKey());
            }
        } catch (UnsupportedOperationException e) {
            System.out.println("[Iterator not implemented yet]");
        }
        while ((s = br.readLine()) != null) {
            String prefix = s.trim();
            if (prefix.isEmpty()) continue;
            List<String> sug;
            try {
                sug = dict.autocompletePrefix(prefix, 5);
                System.out.println("Suggestions for '" + prefix + "': " + sug);
            } catch (UnsupportedOperationException e) {
                System.out.println("[autocomplete not implemented yet for '" + prefix + "']");
            }
        }
    }
}