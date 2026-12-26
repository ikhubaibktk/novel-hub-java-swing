package novelhub.model;

public class Reader extends User {
    public Reader(String username) {
        super(username);
    }

    @Override
    public String getAccountType() {
        return "Reader";
    }

    @Override
    public boolean canPublish() {
        return false;
    }
}
