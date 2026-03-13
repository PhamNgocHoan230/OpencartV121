package pageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;

public class BasePage {
    WebDriver driver;

    /*
    **BasePage này chỉ chứa Constructor**, không có gì khác, **chỉ có Constructor**,
    biến **WebDriver** và **Constructor**, chỉ vậy thôi.
    Và **BasePage này sẽ được extend (kế thừa) vào mọi Page Object class**.
    Vì vậy **BasePage chính là class cha (parent) của tất cả các Page Object class**.
    Tại sao tôi lại làm nó trở thành **parent**?
    Bởi vì **Constructor là giống nhau**, đúng không?
    Nếu bạn tạo **bất kỳ số lượng Page Object class nào**,
    thì với **mỗi Page Object class chúng ta đều phải tạo một Constructor**.
    Vì vậy **thay vì tạo phần này trong từng Page Object class**,
    tôi đã làm như sau:
    * Tôi **tạo một class mới gọi là BasePage**
    * Tôi **định nghĩa biến driver**
    * Tôi **tạo một Constructor**
    Constructor này sẽ **nhận driver làm tham số**,
    và ở đây tôi viết:
    PageFactory.initElements
    */
    public BasePage(WebDriver driver){
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }
}
