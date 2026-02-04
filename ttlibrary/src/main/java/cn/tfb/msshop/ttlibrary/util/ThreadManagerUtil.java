package cn.tfb.msshop.ttlibrary.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author BillXiang
 * @description 采用缓存模式的线程池，如果线程池长度超过处理需要，可灵活回收空闲线程，若无可回收，则新建线程。
 * @date 2019/3/5
 * @modifier
 */
public class ThreadManagerUtil {

    public static ExecutorService sPool = Executors.newCachedThreadPool();

    /***
     *
     * @param task
     */
    public static void start(Runnable task) {
        if (sPool != null && !sPool.isShutdown() && !sPool.isTerminated()) {
            sPool.execute(task);
        }
    }


    /***
     * 关闭线程池
     */
    public static void threadPoolShutdown() {
        if (sPool != null) {
            sPool.shutdown();
        }
    }

}
