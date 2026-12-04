package test;

import org.junit.Test;

import java.io.*;

public class IOTest
{
    @Test
    public void saveToFileTest() throws IOException {
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(new File("./test.txt")));
        bufferedWriter.write("dad\n");
        bufferedWriter.write("da\n");
        bufferedWriter.flush();
    }
}
