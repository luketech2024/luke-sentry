package com.luke.sentry.server.entity;

import java.io.Serializable;
import lombok.Data;

@Data
public class FrontAppBanner implements Serializable {

    /**
     * 应用总数
     */
    private int appTotal;

    /**
     * H5应用数
     */
    private int h5AppTotal;

    /**
     * 小程序应用数
     */
    private int minAppTotal;

    /**
     * 安卓应用数
     */
    private int androidAppTotal;


    private int healthScoreHigh;

    private int healthScoreMid;

    private int healthScoreLow;

}
