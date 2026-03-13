package testCases;

import TestBase.BaseClass;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccountPage;

public class TC002_LoginTest extends BaseClass {
    @Test(groups = {"Sanity", "Master"})
    /*Tôi sẽ thêm một group khác gọi là master.
    master là group tổng, nghĩa là khi chạy group này thì tất cả test case sẽ được chạy.
    Vì vậy login test sẽ thuộc cả sanity và master.
    Account registration test cũng sẽ được thêm vào master.
    Như vậy master group chứa toàn bộ test case của project.*/
// Run | Debug
    public void verify_login()
    {
        logger.info("****** Starting TC_002_LoginTest ******");

        try {
            //HomePage
            HomePage hp = new HomePage(driver);
            hp.clickMyAccount();
            hp.clickLogin();

            //Login Page
            LoginPage lp = new LoginPage(driver);
            //Nên chúng ta cần duy trì test case riêng biệt cho login với thông tin hợp lệ
            lp.setEmail(p.getProperty("email"));
            lp.setPassword(p.getProperty("password"));
            //truyền invalid pass để chụp ảnh màn hình choox kiểm thử bị fail khi sai thông tin đăng nhập
            //lp.setPassword(p.getProperty("invalidPassword"));
            lp.clickLogin();

            //MyAccount
            MyAccountPage macc = new MyAccountPage(driver);
            boolean targetPage = macc.isMyAccountPageExists();

            //trong trường hợp nếu return false. Vậy true false là không khớp, login sẽ
            //chắc chắn fail. Nên nếu bạn muốn giữ một thông báo mô tả, tham số thứ ba bạn cũng có thể
            //truyền. Okay, vậy trong cùng Assert.assertEquals nó sẽ nhận ba tham số. Hai cái đầu tiên
            //nó sẽ so sánh và nếu nó pass thì không có vấn đề gì. Nếu nó fail thì
            //message này sẽ được hiển thị trong console.
            //Assert.assertEquals(targetPage, true, "Login failed");

            Assert.assertTrue(targetPage);
        } catch (Exception e) {
            Assert.fail();
        }
        logger.info("****** Finished TC_002_LoginTest ******");
    }
}
