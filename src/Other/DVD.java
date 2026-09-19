package Other;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public record DVD(String title, int duration, String []vid) {

    public DVD(File file) {
        String name = file.getName();
        int cout = 0;
        ArrayList<String> strings = new ArrayList<>();

        Scanner sc;
        try {
            sc = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        while (sc.hasNextLine()) {
            strings.add(sc.nextLine());
            cout++;
        }

        this(name, cout, strings.toArray(new String[0]));
    }

    @Override
    public boolean equals(Object o) {
        if (o == null)
            return false;
        if (o.getClass() == String.class)
            return this.title.equals((o));
        if (o.getClass() != this.getClass())
            return false;
        final DVD other = (DVD) o;

        return  this.title.equals(other.title);
    }
}
