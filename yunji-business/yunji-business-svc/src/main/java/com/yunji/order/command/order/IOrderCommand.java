package com.yunji.order.command.order;

/**
 * @author : peter-zhu
 * @date : 2025/3/8 13:48
 * @description : TODO
 **/
public interface IOrderCommand<T, R> {

    R execute(T cmd);
}
