package org.compiler.semantic.util;

import org.compiler.semantic.entity.Quaternion;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PrintUtil {

    private static final String DEFAULT_FILE = "semanticOutput.txt";
    /**
     * 将四元式保存到指定文件
     * @param codes
     */
    public static void saveToFile(List<Quaternion> codes,String fileName){

        StringBuilder res = new StringBuilder();
        codes.forEach(code -> {
            res.append(code.toString()).append("\n");
        });
        try (FileOutputStream outputStream = new FileOutputStream(fileName)){
               outputStream.write(res.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
               outputStream.flush();
        }catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public static void saveToFile(List<Quaternion> codes){
        saveToFile(codes,DEFAULT_FILE);
    }

}
