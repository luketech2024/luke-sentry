package com.luke.sentry.server.entity.resp;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
public class ApiInvokerDetail implements Serializable {

    private String httpUrl;

    private String compeleteUrl; //  是- b64EncodeUnicode(encodeURIComponent(window.location.href)) 【必填】 ⻚⾯的url

    private String customerKey; // 是- ⽤户的唯⼀标识, 可以⽤（userId + ⽇期 / uuid + ⽇期）拼接， ⽤户启动程序就将customerKey的值存放在本地， 下次进⼊取本地的customerKey

    private String statusText;

    private Date time;
}
