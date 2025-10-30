package auth.entity;

import auth.utils.views.BaseView;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.util.Optional;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "sub_counties", schema = "public")
@AllArgsConstructor
@NoArgsConstructor
@SQLRestriction(value = "deleted = false")
public class SubCounty extends AbstractAuditableEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonView(BaseView.internalView.class)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    @JsonView(BaseView.CountyView.class)
    private String name;

    @ManyToOne
    @JoinColumn(name = "county_id", referencedColumnName = "id")
    private County county;

}
