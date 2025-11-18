import com.e3mall.common.pojo.E3Result;
import com.e3mall.stock.StockService;
import org.springframework.context.support.ClassPathXmlApplicationContext;

/**
 * 库存服务测试类
 */
public class TestStockService {

    public static void main(String[] args) {
        // 加载Spring配置文件
        ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("classpath:spring/applicationContext-*.xml");
        
        // 获取库存服务实例
        StockService stockService = context.getBean(StockService.class);
        
        // 测试1：锁定库存
        System.out.println("测试1：锁定库存");
        E3Result lockResult = stockService.lockStock(1L, 10, null, null);
        System.out.println("锁定结果：" + lockResult);
        
        if (lockResult.getStatus() == 200) {
            Long lockId = (Long) lockResult.getData();
            
            // 测试2：确认库存
            System.out.println("\n测试2：确认库存");
            E3Result confirmResult = stockService.confirmStock(lockId);
            System.out.println("确认结果：" + confirmResult);
        }
        
        // 测试3：获取库存数量
        System.out.println("\n测试3：获取库存数量");
        Integer stockCount = stockService.getStockCount(1L);
        System.out.println("库存数量：" + stockCount);
        
        context.close();
    }
}
