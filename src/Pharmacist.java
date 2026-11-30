
public class Pharmacist extends User {

    private static final long serialVersionUID = 1L;
    private final String licenseNumber;

    public Pharmacist(
        String id,
        String name,
        String username,
        String password,
        String license
    ) {
        super(id, name, username, password);
        this.licenseNumber = license;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    @Override
    public String getRole() {
        return "Pharmacist";
    }
}
