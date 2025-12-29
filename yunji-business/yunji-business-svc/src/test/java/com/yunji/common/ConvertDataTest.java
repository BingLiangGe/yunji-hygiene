package com.yunji.common;

import com.yunji.common.utils.ConvertDataUtil;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author peter-zhu
 * @date : 2024/10/14 02:29
 * @description : TODO
 **/
public class ConvertDataTest {


    @Test
    public void test() {
        Integer id = 3;
        Map<Integer, Data> dataMap = ConvertDataUtil.getDataMap(() -> getData(id), Data::getId);
        System.out.println(dataMap);
    }

    public List<Data> getData(Integer id) {
        List<Data> list = new ArrayList<Data>();
        list.add(new Data(1, "a"));
        list.add(new Data(2, "b"));
        list.add(new Data(3, "c"));
        return list;
    }


    class Data {
        private Integer id;
        private String name;

        public Data(Integer id, String name) {
            this.id = id;
            this.name = name;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
