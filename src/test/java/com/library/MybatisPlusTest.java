package com.library;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.*;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.ReaderMapper;
import com.library.service.BookService;
import com.library.service.BorrowRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MybatisPlusTest {

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private ReaderMapper readerMapper;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Autowired
    private BookService bookService;

    @Autowired
    private BorrowRecordService borrowRecordService;

    // ==================== 1. 验证数据库连接 ====================
    @Test
    void testConnection() {
        List<Book> books = bookMapper.selectList(null);
        List<Reader> readers = readerMapper.selectList(null);
        List<BorrowRecord> records = borrowRecordMapper.selectList(null);
        System.out.println("图书数量: " + books.size());
        System.out.println("读者数量: " + readers.size());
        System.out.println("借阅记录数量: " + records.size());
        assertTrue(books.size() > 0);
        assertTrue(readers.size() > 0);
        assertTrue(records.size() > 0);
    }

    // ==================== 2. BaseMapper 基础 CRUD ====================
    @Test
    void testBaseMapperCRUD() {
        // insert
        Book book = new Book();
        book.setTitle("测试图书");
        book.setAuthor("测试作者");
        book.setPrice(new BigDecimal("99.99"));
        book.setStock(10);
        int rows = bookMapper.insert(book);
        assertEquals(1, rows);
        Long bookId = book.getId();
        System.out.println("插入图书ID: " + bookId);

        // selectById
        Book selected = bookMapper.selectById(bookId);
        assertNotNull(selected);
        assertEquals("测试图书", selected.getTitle());

        // updateById
        selected.setTitle("更新后的测试图书");
        rows = bookMapper.updateById(selected);
        assertEquals(1, rows);

        // deleteById (逻辑删除)
        rows = bookMapper.deleteById(bookId);
        assertEquals(1, rows);
        // 逻辑删除后 selectById 应返回 null
        assertNull(bookMapper.selectById(bookId));
        System.out.println("逻辑删除后 selectById 返回 null，验证通过");
    }

    // ==================== 3. 条件查询 QueryWrapper ====================
    @Test
    void testQueryWrapper() {
        // 查询价格在 50 到 100 元之间的图书
        QueryWrapper<Book> wrapper1 = new QueryWrapper<>();
        wrapper1.between("price", 50, 100);
        List<Book> books1 = bookMapper.selectList(wrapper1);
        System.out.println("=== 价格在50-100元之间的图书 ===");
        books1.forEach(b -> System.out.println(b.getTitle() + " - " + b.getPrice()));
        assertTrue(books1.size() > 0);

        // 查询书名包含 "Java" 且分类为 "计算机" 的图书
        QueryWrapper<Book> wrapper2 = new QueryWrapper<>();
        wrapper2.like("title", "Java").eq("category", "计算机");
        List<Book> books2 = bookMapper.selectList(wrapper2);
        System.out.println("=== 书名含Java且分类为计算机 ===");
        books2.forEach(b -> System.out.println(b.getTitle() + " - " + b.getCategory()));
        assertTrue(books2.size() > 0);

        // 查询注册日期在 2024-01-01 之后的读者
        QueryWrapper<Reader> wrapper3 = new QueryWrapper<>();
        wrapper3.ge("register_date", "2024-01-01");
        List<Reader> readers = readerMapper.selectList(wrapper3);
        System.out.println("=== 2024-01-01后注册的读者 ===");
        readers.forEach(r -> System.out.println(r.getName() + " - " + r.getRegisterDate()));
        assertTrue(readers.size() > 0);

        // 查询邮箱不为空的读者
        QueryWrapper<Reader> wrapper4 = new QueryWrapper<>();
        wrapper4.isNotNull("email");
        List<Reader> readers2 = readerMapper.selectList(wrapper4);
        System.out.println("=== 邮箱不为空的读者 ===");
        readers2.forEach(r -> System.out.println(r.getName() + " - " + r.getEmail()));
        assertTrue(readers2.size() > 0);
    }

    // ==================== 4. LambdaQueryWrapper 条件查询 ====================
    @Test
    void testLambdaQueryWrapper() {
        // 使用 Lambda 表达式查询价格在 40-90 元之间的图书
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(Book::getPrice, new BigDecimal("40"), new BigDecimal("90"));
        List<Book> books = bookMapper.selectList(wrapper);
        System.out.println("=== LambdaQuery: 价格40-90元 ===");
        books.forEach(b -> System.out.println(b.getTitle() + " - " + b.getPrice()));
        assertTrue(books.size() > 0);

        // Lambda 查询库存大于0的图书
        LambdaQueryWrapper<Book> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.gt(Book::getStock, 0);
        List<Book> books2 = bookMapper.selectList(wrapper2);
        System.out.println("=== LambdaQuery: 库存>0的图书 ===");
        books2.forEach(b -> System.out.println(b.getTitle() + " - 库存:" + b.getStock()));
        assertTrue(books2.size() > 0);
    }

    // ==================== 5. 动态查询 ====================
    @Test
    void testDynamicQuery() {
        // 模拟 searchBooks 方法：多条件可选
        String title = "Java";
        String category = "计算机";
        Double minPrice = 50.0;
        Double maxPrice = 100.0;

        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(title != null, Book::getTitle, title)
               .eq(category != null, Book::getCategory, category)
               .ge(minPrice != null, Book::getPrice, minPrice)
               .le(maxPrice != null, Book::getPrice, maxPrice);
        List<Book> books = bookMapper.selectList(wrapper);
        System.out.println("=== 动态查询结果 ===");
        books.forEach(b -> System.out.println(b.getTitle() + " | " + b.getCategory() + " | " + b.getPrice()));
        assertTrue(books.size() > 0);
    }

    // ==================== 6. UpdateWrapper 更新 ====================
    @Test
    void testUpdateWrapper() {
        // 将"文学"分类的所有图书价格上调 10%
        UpdateWrapper<Book> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("category", "文学")
                     .setSql("price = price * 1.1");
        boolean result = bookService.update(updateWrapper);
        System.out.println("=== 文学类图书价格上调10% ===");
        System.out.println("更新结果: " + result);

        // 将未归还的逾期记录状态改为 OVERDUE
        UpdateWrapper<BorrowRecord> overdueWrapper = new UpdateWrapper<>();
        overdueWrapper.eq("status", "BORROWED")
                      .lt("due_date", LocalDate.now())
                      .set("status", "OVERDUE");
        boolean overdueResult = borrowRecordService.update(overdueWrapper);
        System.out.println("=== 逾期记录更新 ===");
        System.out.println("更新条数: " + overdueResult);
    }

    // ==================== 7. 分页查询 ====================
    @Test
    void testPagination() {
        // 使用 BaseMapper.selectPage 分页
        Page<Book> page = new Page<>(1, 3);
        IPage<Book> result = bookMapper.selectPage(page, null);
        System.out.println("=== 分页查询（第1页，每页3条）===");
        System.out.println("当前页: " + result.getCurrent());
        System.out.println("每页条数: " + result.getSize());
        System.out.println("总条数: " + result.getTotal());
        System.out.println("总页数: " + result.getPages());
        result.getRecords().forEach(b -> System.out.println(b.getId() + " - " + b.getTitle()));
        assertEquals(3, result.getRecords().size());
        assertTrue(result.getTotal() > 0);
        assertTrue(result.getPages() > 0);

        // 自定义分页方法
        IPage<Book> customPage = bookMapper.selectPageVo(new Page<>(1, 3), "计算机");
        System.out.println("=== 自定义分页（分类=计算机）===");
        System.out.println("总条数: " + customPage.getTotal());
        customPage.getRecords().forEach(b -> System.out.println(b.getTitle()));
    }

    // ==================== 8. Service 层测试 ====================
    @Test
    void testServiceLayer() {
        // 测试 Service 分页
        Page<Book> page = bookService.getBooksByPage(1, 5);
        System.out.println("=== Service层分页 ===");
        System.out.println("总条数: " + page.getTotal());
        assertTrue(page.getRecords().size() > 0);

        // 测试减库存
        Book book = bookService.list().get(0);
        int beforeStock = book.getStock();
        boolean reduced = bookService.reduceStock(book.getId(), 1);
        System.out.println("=== 减库存 ===");
        System.out.println("操作前库存: " + beforeStock + ", 操作结果: " + reduced);

        // 测试加库存
        boolean added = bookService.addStock(book.getId(), 1);
        System.out.println("加库存结果: " + added);
        Book afterBook = bookService.getById(book.getId());
        assertEquals(beforeStock, afterBook.getStock());
    }

    // ==================== 9. 多表查询 ====================
    @Test
    void testMultiTableQuery() {
        // 查询张三的借阅详情
        List<BorrowDetailVo> details = borrowRecordService.getBorrowDetailsByReaderId(1L);
        System.out.println("=== 张三的借阅记录 ===");
        details.forEach(d -> System.out.println(
                d.getBookTitle() + " | 借阅:" + d.getBorrowDate()
                + " | 应还:" + d.getDueDate()
                + " | 状态:" + d.getStatus()));
        assertTrue(details.size() > 0);

        // 统计每本书的借阅次数
        List<Map<String, Object>> stats = borrowRecordService.getBorrowCountByBook();
        System.out.println("=== 图书借阅次数统计 ===");
        stats.forEach(m -> System.out.println(
                "图书ID: " + m.get("book_id")
                + ", 书名: " + m.get("book_title")
                + ", 借阅次数: " + m.get("borrow_count")));
        assertTrue(stats.size() > 0);
    }

    // ==================== 10. 逻辑删除验证 ====================
    @Test
    void testLogicDelete() {
        // 验证 selectList 自动过滤已删除数据
        List<Book> books = bookMapper.selectList(null);
        System.out.println("=== selectList 查询（自动过滤逻辑删除）===");
        books.forEach(b -> System.out.println(b.getId() + " - " + b.getTitle()));
        // 所有查到的数据 is_deleted 应该都是 0
        for (Book book : books) {
            assertEquals(0, book.getIsDeleted());
        }
        System.out.println("逻辑删除过滤验证通过");
    }

    // ==================== 11. 库存为0图书删除 ====================
    @Test
    void testDeleteZeroStockBooks() {
        // 删除库存为0的图书
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getStock, 0);
        List<Book> zeroStockBooks = bookMapper.selectList(wrapper);
        System.out.println("=== 库存为0的图书 ===");
        zeroStockBooks.forEach(b -> System.out.println(b.getTitle() + " - 库存:" + b.getStock()));

        if (!zeroStockBooks.isEmpty()) {
            int deleted = bookMapper.delete(wrapper);
            System.out.println("删除了 " + deleted + " 本库存为0的图书（逻辑删除）");
            assertTrue(deleted > 0);
        }
    }
}