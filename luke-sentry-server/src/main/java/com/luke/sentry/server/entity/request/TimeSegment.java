package com.luke.sentry.server.entity.request;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TimeSegment implements Serializable {

    private Long left;

    private Long right;

}
