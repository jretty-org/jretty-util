/* 
 * Copyright (C) 2014-2019 the original author or authors.
 * 
 * Licensed under the Apache License, Version 2.0 (the "License").
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * Create by ZollTy on 2014-2-15 (http://blog.zollty.com/, zollty@163.com)
 */
package org.jretty.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import org.junit.Assert;
import org.junit.Test;

import org.jretty.tesper.LoopExecute;
import org.jretty.tesper.TestTools;

/**
 * @author zollty
 * @since 2014-2-15
 */
public class FileUtilsTest {
    
    static long count=0;
    
    static void findFileTest() throws IOException {
        final String dir = "D:\\1sync\\article\\_posts";
        final String target = "2017-10-27-vpn-ping-problem.html";
        System.out.println(FileUtils.findFile(new File(dir), target));
    }
    
    static void cloneFileTest() throws IOException {
        final String template = "D:\\0sync-local\\git\\fast\\fast-demo-mini\\a";
        final String target = "D:\\0sync-local\\git\\fast\\temp\\a";
        System.out.println(new File(template).isFile());
        FileUtils.cloneFile(new File(template), new File(target));
    }
    
    static void copyFolderTest() throws IOException {
        final String template = "D:\\0sync-local\\git\\fast\\fast-demo-mini\\pom.xml";
        final String target = "D:\\0sync-local\\git\\fast\\temp\\pom.xml";
        FileUtils.copyFolder(template, target);
    }
    
    public static void main(String[] args) throws Exception {
        // testGetFileLength();
        
        
        getTextContentTest();
        
        
    }
    
    static void testPerf() throws Exception {
        final String template = "D:\\0sync-local\\git\\fast\\fast-demo-mini\\pom.xml";
        final String target = "D:\\0sync-local\\git\\fast\\temp\\aaa";
        
        TestTools.loopExecute(new LoopExecute() {
            
            @Override
            public int getLoopTimes() {
                return 100;
            }
            
            @Override
            public void execute() throws Exception {
                // 164.06 ms/n
                FileUtils.copyFolder(template, target);
            }
        });
    }
    
    static void testGetFileLength() throws Exception {
        final String srcUrl = "D:\\WindowsImageBackup\\LAPTOP-RI69UHU9\\Backup 2017-12-12 071326\\c4218075-9b41-4e42-bd4a-781f4cd2b1bb.vhdx";
        
        TestTools.loopExecute(new LoopExecute() {
            
            @Override
            public int getLoopTimes() {
                
                return 10000;
            }
            
            @Override
            public void execute() throws Exception {
                File src = new File(srcUrl);
                count = 100l + src.length(); // 19 GB
            }
        });
        
        System.out.println(count/1024/1024/1024);
    }

    static void getTextContentTest() throws IOException {
        final String path = "D:\\test1\\aa.txt";
        System.out.println(FileUtils.loopFiles(new File(path)));
        System.out.println("---------------");
        System.out.println(FileUtils.getTextContent(new FileInputStream(path), null));
        System.out.println("---------------");
    }

    @Test
    public void testDeleteAllListFilesNull() throws IOException {
        // 模拟listFiles()返回null（目录不可读）时不抛NPE，返回false
        java.io.File tmpDir = new java.io.File(System.getProperty("java.io.tmpdir"), "jretty-del-test-" + System.nanoTime());
        tmpDir.mkdirs();
        new java.io.File(tmpDir, "a.txt").createNewFile();
        java.io.File stub = new java.io.File(tmpDir.getAbsolutePath()) {
            @Override
            public File[] listFiles() {
                return null;
            }
        };
        try {
            Assert.assertFalse(FileUtils.deleteAll(stub));
        } finally {
            tmpDir.listFiles();
            for (File f : tmpDir.listFiles()) {
                f.delete();
            }
            tmpDir.delete();
        }
    }

    @Test
    public void testDeleteAllNormal() throws IOException {
        java.io.File tmpDir = new java.io.File(System.getProperty("java.io.tmpdir"), "jretty-del-test-" + System.nanoTime());
        java.io.File sub = new java.io.File(tmpDir, "sub");
        sub.mkdirs();
        new java.io.File(sub, "a.txt").createNewFile();
        new java.io.File(tmpDir, "b.txt").createNewFile();
        Assert.assertTrue(FileUtils.deleteAll(tmpDir));
        Assert.assertFalse(tmpDir.exists());
    }
}
