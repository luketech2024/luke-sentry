package com.luke.sentry.storage.handle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.influxdb.dto.QueryResult;

/**
 * 查询结果处理器
 */
public class QueryResultHandler {

    /**
     * 查询结果转Map
     * @param queryResult
     * @return
     */
    public static List<Map<String, Object>> resultToMap(QueryResult queryResult) {
        // 一个Map<String, Object>对应一行数据，key表示列名，value表示列值
        // list表示多行数据
        List<Map<String, Object>> mapList = new ArrayList<>();
        List<QueryResult.Result> resultList =  queryResult.getResults();
        //把查询出的结果集转换成对应的实体对象，聚合成list
        for(QueryResult.Result result : resultList){
            List<QueryResult.Series> seriesList = result.getSeries();

            if(seriesList != null && seriesList.size() != 0) {
                for(QueryResult.Series series : seriesList){
                    List<String> columns = series.getColumns();
                    String[] keys =  columns.toArray(new String[columns.size()]);
                    Map<String, String> tags = series.getTags();
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        for(List<Object> value : values){
                            Map<String, Object> map = new HashMap(keys.length);
                            for (int i = 0; i < keys.length; i++) {
                                map.put(keys[i], value.get(i));
                            }
                            if (tags!=null){
                                map.put("tags",tags);
                            }
                            mapList.add(map);
                        }
                    }
                }
            }
        }
        return mapList;
    }

    /**
     * 查询结果转对象
     * @param queryResult
     * @param cls
     * @param <T>
     * @return
     */
    public static <T> List<T> resultToEntity(QueryResult queryResult, Class<T> cls) {
        List<Map<String, Object>> maps = resultToMap(queryResult);
        return JSONArray.parseArray(JSON.toJSONString(maps), cls);
    }


}
