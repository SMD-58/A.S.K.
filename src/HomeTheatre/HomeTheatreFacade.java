package HomeTheatre;

import Other.DVD;

import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class HomeTheatreFacade {
    private final Projector projector;
    private final PlayerDVD player;
    private final haArraylistHA<DVD> disks = new haArraylistHA<>();

    private final LinkedBlockingQueue<Runnable> commands = new  LinkedBlockingQueue<>();
    private Thread mainThread;
    private volatile boolean isRunning = false;
    private volatile Integer speed = 33333;
    private final LinkedBlockingQueue<Integer> incrSpeed = new LinkedBlockingQueue<>();
    private final LinkedBlockingQueue<Integer> decrSpeed = new LinkedBlockingQueue<>();

    public HomeTheatreFacade(String title, int cols, int rows, float font_size) {
        this.projector = new Projector(title, cols, rows, font_size);
        this.player = new  PlayerDVD();
    }

    public String addDisk(DVD disk){
        if(this.disks.contains(disk)){
            return "Диск " + disk.title() + " уже добавлен";
        } else {
            this.disks.add(disk);
            return "\n";
        }
    }

    public String removeDisk(DVD disk){
        if(this.disks.contains(disk)){
            this.disks.remove(disk);
            return "\n";
        } else
            return "Диск " +  disk.title() + " не найден";
    }

    public String play(String film){
        if(this.disks.contains(film)){
            DVD disk = disks.get(this.disks.indexOf(film));

            commands.offer( () -> player.start(disk) );
            this.mainLoop();

            Scanner sc = new Scanner(System.in);
            boolean exit = false;
            while (!exit) {
                String[] line = sc.nextLine().trim().toLowerCase().split(" ");
                String command = line[0];
                String arg = (line.length == 2 ? line[1] : "");
                switch (command) {
                    case "r" -> commands.offer(player::changeRepeat);
                    case "s" -> commands.offer(player::pause);
                    case "d" -> commands.offer(player::next);
                    case "a" -> commands.offer(player::previous);
                    case "w" -> commands.offer(player::resume);
                    case "q" -> {
                        commands.offer(player::stop);
                        exit = true;
                    }
                    case "x" -> {
                        commands.offer(this::incrPlaySpeed);
                        incrSpeed.add(Integer.parseInt(arg));
                    }
                    case "z" -> {
                        commands.offer(this::decrPlaySpeed);
                        decrSpeed.add(Integer.parseInt(arg));
                    }
                    default -> System.out.println("Неизвестная команда");
                }
            }

            return "\n";
        } else
            return "Не удалось проиграть диск " +  film;
    }

    public void off(){
        isRunning = false;
        commands.offer(player::stop);

        if (mainThread != null && mainThread.isAlive()) {
            try {
                mainThread.join(500);
            } catch (InterruptedException ignored) {}
        }

        projector.close();
    }

    private void mainLoop(){
        if(mainThread != null && mainThread.isAlive()) return;

        isRunning = true;
        mainThread = new Thread(() -> {
            while (isRunning) {
                try {
                    Runnable cmd = commands.poll(speed, TimeUnit.MICROSECONDS);
                    if (cmd != null) {
                        try {
                            cmd.run();
                        } catch (Throwable t) {
                            System.out.println("[Ошибка команды] " + t.getMessage());
                        }
                    }

                    if (player.isPlaying()) {
                        String frame = player.step();
                        if (frame != null) {
                            projector.frame(frame);
                        }
                    }
                } catch (InterruptedException ignored) { break; }
            }

        }, "home-theatre-loop");

        mainThread.start();
    }

    private void incrPlaySpeed() {
        this.speed = Math.max(6944, speed - incrSpeed.poll());
    }

    private void decrPlaySpeed() {
        this.speed = Math.min(140000, speed + decrSpeed.poll());
    }

    private static class haArraylistHA<E> extends ArrayList<E> {

        @Override
        public int indexOf(Object o) {
            if (o == null) {
                for (int i = 0; i < size(); i++) {
                    if (get(i) == null) {
                        return i;
                    }
                }
            } else {
                for (int i = 0; i < size(); i++) {
                    if (get(i).equals(o)) {
                        return i;
                    }
                }
            }
            return -1;
        }
    }

}


