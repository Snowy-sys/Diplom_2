package pojomodels;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserChangeDataPojo {

    private String email;
    private String password;
    private String name;

    public UserChangeDataPojo(String password, String name) {
        this.password = password;
        this.name = name;
    }
}
