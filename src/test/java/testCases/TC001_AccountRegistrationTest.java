package testCases;

import TestBase.BaseClass;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.AccountRegistrationPage;
import pageObjects.HomePage;

public class TC001_AccountRegistrationTest extends BaseClass {

    @Test(groups = {"Regression", "Master"})
     /*Tôi sẽ thêm một group khác gọi là master.
    master là group tổng, nghĩa là khi chạy group này thì tất cả test case sẽ được chạy.
    Vì vậy login test sẽ thuộc cả sanity(test nhanh các chức năng chính) và master.
    Account registration test cũng sẽ được thêm vào master.
    Như vậy master group chứa toàn bộ test case của project.*/
    public void verify_account_registration()
    {
        //thực hiện ghi vào nhật ký
        logger.info("***** Starting TC001_AccountRegistrationTest *****");

        try {//cho vào khối try catch để nếu có bất kỳ ngoại lệ ở bất kỳ bước nào nó sẽ tự động được xử lý
            HomePage hp = new HomePage(driver);

            hp.clickMyAccount();
            logger.info("Clicked on MyAccount Link ");

            hp.clickRegister();
            logger.info("Clicked on Register Link ");

            AccountRegistrationPage regpage = new AccountRegistrationPage(driver);

            logger.info("Providing customer details...");
            regpage.setFirstName(randomString().toUpperCase());
            regpage.setLastName(randomString().toUpperCase());
        /*Bây giờ chúng ta hãy làm thêm vài thứ nữa, vì test case này vẫn chưa hoàn chỉnh.
        Ở lần chạy đầu tiên, tôi đã chạy test case và nó đã pass.
        Bây giờ tôi chạy test case lần thứ hai, hãy quan sát.
        Khi chạy lần thứ hai, điều gì xảyra?
        Email address đã được đăng ký rồi.
        Điều đó có nghĩa là chúng ta không thể dùng cùng một email cho mỗi lần chạy test.
        Với mỗi lần đăng ký, chúng ta không thể truyền cùng một email.
        Vì vậy test của tôi bị fail.
        Vậy chúng ta phải giải quyết vấn đề này như thế nào?
        Mỗi lần chạy test, chúng ta phải truyền một email khác nhau.
        Vì vậy chúng ta cần tạo email ngẫu nhiên (random).
        Bây giờ chúng ta phải tạo test data ngẫu nhiên.
        Có hai loại test data:
        1️⃣ Static Test Data
        Đây là dữ liệu được chuẩn bị trước khi chạy test case.
        Dữ liệu này không thay đổi.
        2️⃣ Dynamic Test Data
        Đây là dữ liệu được tạo ra trong lúc chạy test (runtime).
        Nó được tạo ngẫu nhiên mỗi lần chạy.
        Vì vậy thông thường chúng ta sẽ có:
        Static test data
        Random / Dynamic test data
        Bây giờ hãy xem console message.
        Test case của tôi đã fail.
        Nó mở trang web, cố gắng nhập tất cả dữ liệu, nhưng bị lỗi.
        Nếu bạn quay lại console, bạn sẽ thấy:
        expected: Your Account Has Been Created
        Nhưng lỗi lại là:
        no such element
        unable to locate element
        Tại sao?
        Bởi vì element của confirmation message không xuất hiện.
        Trang không hiển thị thông báo tạo tài khoản thành công,
        vì email đã tồn tại.
        Do đó Selenium không tìm thấy element, nên nó throw exception.
        Vì vậy chúng ta cần giải quyết vấn đề email này.
        Mỗi lần chạy test:
        Lần đầu → Pass
        Lần thứ hai → Fail (vì email trùng)
        Cho nên chúng ta cần tạo email ngẫu nhiên.
        Bây giờ chúng ta cần email ngẫu nhiên.
        Chúng ta chỉ cần gọi method này:
        randomString()
        Nhưng chỉ random string thôi chưa đủ,
        vì email phải đúng định dạng email.
        Vì vậy chúng ta nối thêm domain:
        randomString() + "@gmail.com"
        Ví dụ:
        abxyt@gmail.com
        pqwer@gmail.com
        Phần đầu random, phần sau @gmail.com cố định.
        Như vậy mỗi lần chạy test
        email sẽ khác nhau
        test không bị fail vì trùng email
        Và test case sẽ chạy thành công mỗi lần.*/
            regpage.setEmail(randomString() + "@gmail.com"); // randomly generated the email
            regpage.setTelephone(randomeNumber());

            String password = randomeAlphaNumeric(); //gọi hàm này một lần thôi mới ko bị sai, gọi 2 lần là ra 2 chuỗi khác nhau

            regpage.setPassword(password);
            regpage.setConfirmPassword(password);

            regpage.setPrivacyPolicy();
            regpage.clickContinue();

            logger.info("Validating expected message...");
            String confmsg = regpage.getConfirmationMsg();
            if (confmsg.equals("Your Account Has Been Created!"))
            {
                Assert.assertTrue(true);
            }
            else
            {
                //nếu có bất kỳ lỗi nào xảy ra cần ghi nhật ký lỗi
                logger.error("Test fail..."); //đây là ghi nhật ký lỗi
                //ghi nật ký gỡ lỗi, nếu chỉ sửa thẻ <root level="Debug"> ở trong thẻ <Loggers> ở trong file log4j2.xml là không đủ nếu ta
                //muốn ghi nhật ký gỡ lỗi thì ta cần thiết lập câu lệnh này nữa:
                logger.debug("Debug logs..."); //đây là đang ghi nhật ký gỡ lỗi, mun ghi được nhật ký gỡ lỗi thì bắt buộc phải để root level = "Debug" đó nếu để là info thì sẽ không ghi lỗi được vì info thấp hơn debug nên nó chỉ bao gồm các cấp độ từ info trở về sau
                //nếu catch được tực thi thì bài test bị fail nên cần khẳng định:
                Assert.assertTrue(false);
            }
        } catch (Exception e) {

            Assert.fail();
        }
        logger.info("***** Finished TC001_AccountRegistrationTest *****");
    }
}
