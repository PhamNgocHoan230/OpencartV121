package pageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class HomePage extends BasePage{

    /*Đây là page object class của trang HomePage mà chúng ta đã tạo cho trang chủ.
    Class này được extend từ BasePage.
    Khi tôi extend BasePage, thì bất kỳ constructor và biến nào được tạo trong BasePage cũng thuộc về HomePage, đúng không?
    Đúng vậy.
    Bây giờ trong HomePage, chúng ta không cần tạo lại biến driver,
    bởi vì chúng ta đã tạo nó trong BasePage rồi.
    Trong HomePage, chúng ta tạo một constructor khác,
    bởi vì tên constructor phải giống với tên class.
    Vì vậy nếu không tạo constructor này, chúng ta không thể gọi constructor của class cha (parent class).
    Đây chính là inheritance (kế thừa) để đạt được reusability (tái sử dụng).
    Vậy từ HomePage (child class) chúng ta có thể gọi constructor của parent class không?
    Có hay không?
    Có, chúng ta hoàn toàn có thể gọi constructor của parent class.
    Chúng ta đã học rằng trong inheritance, có 3 thứ có thể gọi từ class cha:
    Biến của class cha (parent variable)
    Method của class cha (parent method)
    Constructor của class cha (parent constructor)
    Và chúng ta gọi constructor của class cha bằng từ khóa super.
    Chính điều này tôi đã làm ở đây.
    Tôi tạo một constructor với tên giống class,
    và tôi nhận driver từ test case.
    Sau đó driver này sẽ được truyền vào.
    Thay vì gọi:
    PageFactory.initElements()
    ở đây, tôi truyền driver trực tiếp vào constructor của class cha.
    Tôi truyền driver vào constructor của parent class.
    Và bên trong class cha, constructor đó sẽ:
    nhận driver
    khởi tạo driver
    gọi PageFactory.initElements
    Đây là công việc chỉ cần làm một lần.
    Từ bây giờ trở đi, bất kỳ Page Object class nào bạn tạo mới,
    class đó phải extend từ BasePage.
    BasePage không chứa:
    web elements
    action methods
    Nó chỉ là một thành phần có thể tái sử dụng cho tất cả các Page Object classes.
    Vì vậy tất cả Page Object classes đều phải kế thừa từ BasePage.
    Tại sao chúng ta làm như vậy?
    Để đạt được tính tái sử dụng (reusability).
    Ý tưởng rất đơn giản:
    Thay vì viết
    PageFactory.initElements()
    trong mọi class,
    chúng ta tạo một class riêng,
    và trong class đó chỉ viết phần constructor.
    Vậy là xong.
    Bây giờ quay lại page object class chính.
    Chúng ta đã tạo một constructor,
    và truyền driver này vào constructor của parent class.
    Điều đó có nghĩa là driver đã được khởi tạo (initiated).*/
    public HomePage(WebDriver driver)
    {
        /*super(driver) nghĩa là gì?
        Gọi constructor của class cha (BasePage) và truyền driver vào đó.*/
        /*super     	truy cập class cha
        super()	        gọi constructor của class cha
        super(driver)	gọi constructor của cha và truyền tham số*/
        super(driver);
        /*
        **Bất cứ khi nào bạn tạo một page object class thì nó sẽ chứa ba phần.**
        Phần thứ nhất là **Constructor**,
        phần thứ hai là **Locator**,
        phần thứ ba là **Action methods**.
        Điều này chúng ta đã hiểu ở các buổi trước.
        Vì vậy đây là **Constructor** mà chúng ta đã tạo, và **tên Constructor phải giống với tên của class**.
        Constructor sẽ **nhận driver làm tham số**.
        Thực ra ở đây chúng ta phải viết:
        PageFactory.initElements
        Nhưng tôi đã **không viết nó ở đây**, bởi vì tôi đã **tách Constructor ra một class riêng**.
        Lý do là vì **tất cả các page object class đều chứa Constructor**, đúng không?
        Vì vậy **thay vì viết Constructor trong mỗi page object class**,
        tôi đã **tách Constructor ra một class khác**, và class đó sẽ **được các page object class kế thừa (extends)**.
        ví dụ ở đây **tôi đã tạo thêm một class nữa gọi là BasePage**.
        Và **BasePage này chứa gì?**
        **BasePage chỉ chứa Constructor**,
        không có gì khác, **chỉ có Constructor**.
        Nó chỉ gồm:
        * **biến WebDriver**
        * **Constructor**
        **Chỉ vậy thôi.**
        */
    }

    @FindBy(xpath="//span[normalize-space()='My Account']")
    WebElement lnkMyaccount;

    @FindBy(xpath="//a[normalize-space()='Register']")
    WebElement lnkRegister;

    @FindBy(linkText = "Login")  // Login link added
    WebElement linkLogin;

    public void clickMyAccount()
    {
        lnkMyaccount.click();
    }

    public void clickRegister()
    {
        lnkRegister.click();
    }

    public void clickLogin()
    {
        linkLogin.click();
    }
}
