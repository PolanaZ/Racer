//class responsible for checkpoints and finishes.
class Flag {
    int group;
    Integer[] pos;
    boolean isActivated = false;
    FlagManager manager;

    public Flag(int id, Integer[] position, FlagManager manager) {
        this.group = id;
        this.pos = position;
        this.manager = manager;
    }

    public void setActivated(boolean achieved) {
        this.isActivated = achieved;
    }

    public boolean isFinish() {
        return group == 0;
    }
}
