import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//controller class for flag.
public class FlagManager {

    List<Flag> flags = new ArrayList<>();
    HashMap<Integer,Boolean> groupsStatus = new HashMap<>();

    //adding flags to control
    public void addFlag(Flag flag){
        this.flags.add(flag);
        if (!flag.isFinish()) {
            groupsStatus.put(flag.group, false); // Initialize group activity
        }
    }

    public void setGroupStatus(boolean status, Integer group){
        groupsStatus.put(group,status);
    }

    //Checks if all flag groups are reached (excluding finish group)
    public boolean isAllAchieved(){
        for (Boolean isActivated : groupsStatus.values()){
            if (!isActivated){
                return false;
            }
        }
        return true;
    }

    //Set all groups to unachieved
    public void deactivateAll(){
        for (Flag flag : flags){
            flag.setActivated(false);
        }
        for (Map.Entry<Integer, Boolean> state : groupsStatus.entrySet()){
            groupsStatus.put(state.getKey(),false);
        }
    }

}
