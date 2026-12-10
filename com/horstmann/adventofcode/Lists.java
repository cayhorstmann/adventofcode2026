package com.horstmann.adventofcode;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;

public class Lists {
    public static <T> T middle1(List<T> oddSizeList) { return oddSizeList.get(oddSizeList.size() / 2); }

    public static <T> List<T> middle2(List<T> evenSizeList) { 
        int m = evenSizeList.size() / 2;
        return List.of(evenSizeList.get(m), evenSizeList.get(m + 1)); 
    }

    public static <T> List<T> withoutFirst(List<T> lst) { return lst.subList(1, lst.size()); }

    public static <T> List<T> withoutLast(List<T> lst) { return lst.subList(0, lst.size() - 1); }

    public static <V> List<V> append(List<V> vs, V v) {
        List<V> result = new ArrayList<V>(vs);
        result.add(v);
        return result;
    }

    public static <V> List<V> prepend(V v, List<V> vs) {
        List<V> result = new ArrayList<V>();
        result.add(v);
        result.addAll(vs);
        return result;
    }
    
    public static <V> void swap(List<V> vs, int i, int j) {
    	V temp = vs.get(i);
    	vs.set(i, vs.get(j));
    	vs.set(j, temp);
    }
    
    // https://en.wikipedia.org/wiki/Heap%27s_algorithm
    // TODO: Rewrite as iterator/stream
    public static <V> List<List<V>> permutations(List<V> vs) {
    	List<Integer> c = new ArrayList<>();
    	List<V> a = new ArrayList<>();
    	for (int i = 0; i < vs.size(); i++) {
    		c.add(0);
    		a.add(vs.get(i));
    	}
    	List<List<V>> result = new ArrayList<>();
    	result.add(new ArrayList<>(a));
    	int i = 1;
    	while (i < c.size()) {
    		if (c.get(i) < i) {
    			if (i % 2 == 0) {
    				swap(a, 0, i);
    			} else {
    				swap(a, c.get(i), i);
    			}
    			result.add(new ArrayList<>(a));
        		c.set(i, c.get(i) + 1);
        		i = 1;
    		} else {
    			c.set(i, 0);
    			i++;
    		}
    	}
    	return result;
    }
}
