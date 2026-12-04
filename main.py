import os
import webbrowser
from kivy.app import App
from kivy.lang import Builder
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.popup import Popup
from kivy.uix.label import Label
from kivy.uix.textinput import TextInput
from kivy.uix.button import Button
from kivy.storage.jsonstore import JsonStore

KV = """
BoxLayout:
    orientation: "vertical"
    padding: 18
    spacing: 12
    canvas.before:
        Color:
            rgba: 0.035, 0.07, 0.13, 1
        Rectangle:
            pos: self.pos
            size: self.size
    Label:
        text: "GMAIL CREATOR PRO"
        font_size: "24sp"
        bold: True
        color: 0.2, 0.8, 1, 1
        size_hint_y: None
        height: "55dp"
    Label:
        text: "আপনার Gmail অ্যাকাউন্ট ম্যানেজার"
        color: 1, 1, 1, 1
    Spinner:
        id: country
        text: "দেশ নির্বাচন করুন"
        values: ["Bangladesh", "United States", "United Kingdom", "India", "Canada", "Australia"]
        size_hint_y: None
        height: "48dp"
    Button:
        text: "Google Signup খুলুন"
        size_hint_y: None
        height: "52dp"
        background_color: 0.1, 0.5, 0.9, 1
        on_release: app.open_signup()
    Button:
        text: "নতুন অ্যাকাউন্টের ইমেইল সংরক্ষণ"
        size_hint_y: None
        height: "52dp"
        on_release: app.add_account()
    Button:
        text: "সংরক্ষিত অ্যাকাউন্ট দেখুন"
        size_hint_y: None
        height: "52dp"
        on_release: app.show_accounts()
    Label:
        id: status
        text: "সিস্টেম প্রস্তুত"
        color: 0.2, 1, 0.5, 1
    Widget:
"""

class GmailCreatorApp(App):
    def build(self):
        self.title = "Gmail Creator Pro"
        self.store = JsonStore(os.path.join(self.user_data_dir, "accounts.json"))
        return Builder.load_string(KV)

    def open_signup(self):
        webbrowser.open("https://accounts.google.com/signup")
        self.root.ids.status.text = "Google Signup পেজ খোলা হয়েছে"

    def add_account(self):
        layout = BoxLayout(orientation="vertical", padding=10, spacing=10)
        email = TextInput(hint_text="আপনার Gmail ঠিকানা লিখুন", multiline=False)
        save = Button(text="সংরক্ষণ করুন", size_hint_y=None, height="48dp")
        layout.add_widget(Label(text="Gmail ঠিকানা"))
        layout.add_widget(email)
        layout.add_widget(save)
        popup = Popup(title="অ্যাকাউন্ট সংরক্ষণ", content=layout, size_hint=(0.9, 0.4))
        def save_email(instance):
            address = email.text.strip().lower()
            if not address.endswith("@gmail.com") or "@" not in address:
                self.root.ids.status.text = "সঠিক Gmail ঠিকানা লিখুন"
                return
            key = str(len(self.store.keys()) + 1)
            self.store.put(key, email=address)
            self.root.ids.status.text = "অ্যাকাউন্ট সংরক্ষিত হয়েছে"
            popup.dismiss()
        save.bind(on_release=save_email)
        popup.open()

    def show_accounts(self):
        accounts = [self.store.get(key)["email"] for key in self.store.keys()]
        message = "\n".join(accounts) if accounts else "এখনো কোনো অ্যাকাউন্ট সংরক্ষণ করা হয়নি"
        Popup(title="সংরক্ষিত অ্যাকাউন্ট", content=Label(text=message), size_hint=(0.9, 0.6)).open()

if __name__ == "__main__":
    GmailCreatorApp().run()
