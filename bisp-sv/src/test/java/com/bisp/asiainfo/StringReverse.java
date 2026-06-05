package com.bisp.asiainfo;

import org.junit.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

@SpringBootTest
public class StringReverse {

    @Test
    public void test() {
        String str = "abcdefg";
        String str1 = "abcdefg";
        StringBuffer Str2= new StringBuffer("abcd");
        Str2.reverse();
        System.out.println("Str2"+Str2);
        StringBuffer sb = new StringBuffer(str);
        sb.reverse();
        System.out.println(sb);
    }
    @Test
    public void test1() {
       String a = "abcdefg  ";
       System.out.println( a.indexOf("a"));
       a.lastIndexOf("a");
       System.out.println( a.indexOf("a"));
       System.out.println( a.charAt(2));
       System.out.println( a.replace("a", "b"));
        System.out.println(a.trim());
        System.out.println(a.split("c"));
    }
    @Test
    public void test2() {
        String a = "abcdefg";
        byte[] bytes = a.getBytes();
        for (int i = 0; i < bytes.length; i++) {
            //数组遍历
            System.out.println(a.charAt(i));
            System.out.println(bytes[i]);
        }
    }

    @Test
    public void test3() {
        int[] a = {1,2,3,4,5,6,7,8,9,10};
        //数组转列表
        System.out.println(Arrays.toString(a));
        System.out.println(Arrays.asList(a));

        Vector<Integer> vector = new Vector<>();
        vector.add(1);
        vector.add(2);
        vector.add(3);
        for (int i = 0; i < vector.size(); i++) {

            System.out.println(vector.get(i));

        }
    }

    @Test
    public void test4() {
        ExecutorService executorService = Executors.newCachedThreadPool();

    }
}
