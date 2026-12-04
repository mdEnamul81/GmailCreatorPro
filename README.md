# Gmail Creator Pro

বাংলা ইন্টারফেসসহ Kivy Android অ্যাপ।

## ফিচার
- Google-এর অফিসিয়াল Signup পেজ খোলে।
- ব্যবহারকারীর দেওয়া Gmail ঠিকানা অ্যাপের ব্যক্তিগত স্টোরেজে সংরক্ষণ করে।
- সংরক্ষিত ঠিকানার তালিকা দেখায়।

এই অ্যাপ Gmail অ্যাকাউন্ট স্বয়ংক্রিয়ভাবে তৈরি করে না এবং Google-এর CAPTCHA, ফোন যাচাই বা অন্যান্য নিরাপত্তা ব্যবস্থা এড়ায় না।

## APK Build
GitHub Actions-এ "Build Gmail Creator Pro APK" workflow push বা manual dispatch-এ চালু হয়। সফল হলে Actions run-এর Artifacts থেকে debug APK ডাউনলোড করা যাবে।


## Android build
The GitHub Actions workflow accepts Android SDK licenses automatically before compiling the debug APK.
