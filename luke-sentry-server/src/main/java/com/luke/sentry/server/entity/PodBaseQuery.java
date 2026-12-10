package com.luke.sentry.server.entity;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

@Data
public class PodBaseQuery extends AppBaseQuery implements Serializable {

    @NotEmpty(message = "pod容器不能为空")
    private String pod;

}
