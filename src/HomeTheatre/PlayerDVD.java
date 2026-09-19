package HomeTheatre;

import Other.DVD;

class PlayerDVD {
    private enum State{ PLAYING, PAUSED, STOPPED}
    private DVD currDisk;
    private State currState =  State.STOPPED;
    private int currStr;
    private boolean repeat = false;

    String step(){
        if (currState != State.PLAYING || currDisk == null) return null;
        if (currStr >= currDisk.duration()){
            if(repeat){
                currStr = 1;
            } else {
                currState = State.STOPPED;
                return currDisk.vid()[currDisk.duration() - 1];
            }
        }

        String frame = currDisk.vid()[currStr - 1];
        currStr++;
        return frame;
    }

    void start(DVD disk){
        currDisk = disk;
        currState = State.PLAYING;
        currStr = 1;
    }

    void resume(){
        if(currState == State.PAUSED)
            currState = State.PLAYING;
    }

    void pause(){
        if(currState == State.PLAYING) {
            currState = State.PAUSED;
            currStr--;
        }
    }

    void stop(){
        currState = State.STOPPED;
    }

    void next(){
        if (currDisk == null) return;
        if (currState == State.PAUSED)
            currStr = Math.min(currStr + 1 + 142, currDisk.duration());
        if (currState == State.PLAYING)
            currStr = Math.min(currStr + 142, currDisk.duration());
    }

    void previous(){
        if (currDisk == null) return;
        if (currState == State.STOPPED) {
            currState = State.PLAYING;
            currStr = 1;
            return;
        }
        if (currState == State.PAUSED){
            currStr = Math.max(currStr - 1 - 142, 1);
            return;
        }
        currStr = Math.max(currStr - 2 - 142, 1);
    }

    public boolean isPlaying() {
        return currState == State.PLAYING && currDisk != null && currStr <= currDisk.duration();
    }

    public void changeRepeat(){
        this.repeat = !repeat;
    }
}
