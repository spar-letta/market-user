package auth.entity;

import auth.utils.views.BaseView;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "counties", schema = "public")
@AllArgsConstructor
@NoArgsConstructor
@SQLRestriction(value = "deleted = false")
public class County extends AbstractAuditableEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonView(BaseView.internalView.class)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    @JsonView({BaseView.CountyView.class, BaseView.UserCreatedDetailedView.class})
    private String name;

    @Column(name = "county_code")
    @JsonView({BaseView.CountyView.class, BaseView.UserCreatedDetailedView.class})
    private String code;

    @Transient
    private List<String> subCountyNames = new ArrayList<>();

    public County(String name, String code, List<String> subCountyNames) {
        this.name = name;
        this.code = code;
        this.subCountyNames = subCountyNames;
    }
}
