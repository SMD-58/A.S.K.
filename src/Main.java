import HomeTheatre.HomeTheatreFacade;
import Other.DVD;

import java.io.File;

public class Main {
    public static void main(String[] args) {

//        String filePath = args[0];

//        int  cols = Integer.parseInt(args[1]);
//        int rows = Integer.parseInt(args[2]);
        int  cols = 720;
        int rows = 270;
        float font_size = 1f;
//        if(args.length > 3)
//            font_size = Float.parseFloat(args[3]);

//        String filePath = "C:/ТелегаЗ/bad_apple_frames (2).txt";
        String filePath = "C:/.pr4Test/bad_apple_frames.txt";
        File file = new File(filePath);

        DVD disk = new DVD(file);

        HomeTheatreFacade theatre = new HomeTheatreFacade("Театральное", cols, rows, font_size);
        System.out.print(theatre.addDisk(disk));

        System.out.print(theatre.play(file.getName()));

        theatre.off();
    }
}