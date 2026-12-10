package com.luke.sentry.server.entity.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomEventResp {

    private Long id;

    private String eventType;

    private String eventDesc;

}
