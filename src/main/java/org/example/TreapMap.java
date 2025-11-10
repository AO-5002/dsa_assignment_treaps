package org.example;

import java.util.*;
import java.util.AbstractMap.SimpleEntry;

/** Treap-backed map: BST by key (K must be Comparable), heap by random priority. */
public class TreapMap<K extends Comparable<K>, V> implements Iterable<Map.Entry<K,V>> {

    static final class Node<K,V> {
        K key;
        V val;
        int pri;                 // random priority (max-heap)
        Node<K,V> left, right;
        Node(K k, V v, int p) { key = k; val = v; pri = p; }
    }

    private Node<K,V> root;

    /* ================= Rotations ================= */
    private Node<K,V> rotateRight(Node<K,V> y) {
        Node<K,V> x = y.left;
        y.left = x.right;
        x.right = y;
        return x;
    }
    private Node<K,V> rotateLeft(Node<K,V> x) {
        Node<K,V> y = x.right;
        x.right = y.left;
        y.left = x;
        return y;
    }

    /* ================= Insert / Put ================= */
    public V put(K key, V value) {
        Holder<V> old = new Holder<>();
        root = insert(root, key, value, old);
        return old.set ? old.val : null;
    }

    static final class Holder<V> { boolean set; V val; }

    private Node<K,V> insert(Node<K,V> t, K k, V v, Holder<V> old) {
        // TODO: BST insert by key; if exists, replace value (set Holder) and return
        // On unwind, rotate if child priority > parent priority to restore heap
        if (t == null) {
            return new Node<>(k, v, new Random().nextInt());
        }
        int c = k.compareTo(t.key);
        if (c < 0) {
            t.left = insert(t.left, k, v, old);
            if (t.left.pri > t.pri) {
                t = rotateRight(t);
            }
        } else if (c > 0) {
            t.right = insert(t.right, k, v, old);
            if (t.right.pri > t.pri) {
                t = rotateLeft(t);
            }
        } else {
            old.set = true;
            old.val = t.val;
            t.val = v;
        }
        return t;
    }

    /* ================= Get / GetOrDefault / Increment ================= */
    public V get(K key) {
        // TODO: standard BST search; return value or null
        Node<K,V> t = root;
        while (t != null) {
            int c = key.compareTo(t.key);
            if (c < 0) {
                t = t.left;
            } else if (c > 0) {
                t = t.right;
            } else {
                return t.val;
            }
        }
        return null;
    }



    /** Convenience for word-count where V = Integer. */
    @SuppressWarnings("unchecked")
    public void increment(K key) {
        // TODO: if key exists, ++value; else put(key, 1)
        V v = get(key);
        if (v != null) {
            put(key, (V) Integer.valueOf(((Integer) v) + 1));
        } else {
            put(key, (V) Integer.valueOf(1));
        }
    }

    /* ================= Iterator (in-order) ================= */
    @Override
    public Iterator<Map.Entry<K, V>> iterator(){
        return new Iterator<Map.Entry<K,V>>(){
            Deque<Node<K,V>> st = init();
            private Deque<Node<K,V>> init(){
                Deque<Node<K,V>> d = new ArrayDeque<>();
                pushLeft(root, d);
                return d;
            }
            private void pushLeft(Node<K,V> t, Deque<Node<K,V>> d){
                while (t != null){ d.push(t); t = t.left; }
            }
            public boolean hasNext(){ return !st.isEmpty(); }
            public Map.Entry<K,V> next(){
                if (!hasNext()) throw new NoSuchElementException();
                Node<K,V> cur = st.pop();
                if (cur.right != null) pushLeft(cur.right, st);
                return new SimpleEntry<>(cur.key, cur.val);
            }
        };
    }

    /* ================= autocomplete ================= */
    public List<K> autocompletePrefix(String prefix, int k) {
        // TODO: start at lowerBound(prefix), then limited inorder collecting up to k keys starting with prefix
        List<K> r = new ArrayList<>();
        Node<K,V> t = root;
        while (t != null) {
            String s = t.key.toString();
            int c = prefix.compareTo(s);
            if (c <= 0) {
                if (s.startsWith(prefix)) {
                    break;
                }
                t = t.left;
            } else {
                t = t.right;
            }
        }
        if (t != null) {
            collect(t, prefix, k, r);
        }
        return r;
    }

    private void collect(Node<K,V> t, String prefix, int k, List<K> r) {
        if (t == null || r.size() >= k) return;
        collect(t.left, prefix, k, r);
        if (r.size() >= k) return;
        if (t.key.toString().startsWith(prefix)) {
            r.add(t.key);
        } else {
            return;
        }
        collect(t.right, prefix, k, r);
    }

    /* ================= Debug helpers (optional) ================= */
    public boolean validateHeap() { return validateHeap(root); }
    private boolean validateHeap(Node<K,V> t) {
        if (t == null) return true;
        if (t.left  != null && t.left.pri  > t.pri) return false;
        if (t.right != null && t.right.pri > t.pri) return false;
        return validateHeap(t.left) && validateHeap(t.right);
    }

    public void dump() { dump(root, 0); }
    private void dump(Node<K,V> t, int d) {
        if (t == null) return;
        dump(t.right, d+1);
        System.err.println("  ".repeat(d) + "(" + t.pri + ") " + t.key + " -> " + t.val);
        dump(t.left, d+1);
    }
}