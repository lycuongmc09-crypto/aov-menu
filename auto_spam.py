# auto_spam.py - auto type messages into focused window
# pip install pyautogui keyboard
import time

MESSAGE = ""
WORDLIST = ["acorn", "anchor", "apple", "apron", "arrow"]
INTERVAL = 1.5
COUNT = 0  # 0 = run until F10

try:
    import pyautogui
    import keyboard
    HAS_DEPS = True
except ImportError:
    HAS_DEPS = False


def main():
    if not HAS_DEPS:
        print("Missing deps. Run: pip install pyautogui keyboard")
        print("Test run with wordlist:")
        for i, w in enumerate(WORDLIST[:3], 1):
            print(f"[{i}] {w}")
        return

    pyautogui.FAILSAFE = True
    print("Focus Discord #spam-chat in 3 seconds... (F10 to stop)")
    time.sleep(3)

    sent = 0
    idx = 0
    while True:
        if keyboard.is_pressed("f10"):
            print("Stopped with F10")
            break

        msg = MESSAGE if MESSAGE else WORDLIST[idx % len(WORDLIST)]
        pyautogui.typewrite(msg, interval=0.02)
        pyautogui.press("enter")
        sent += 1
        idx += 1
        print(f"[{sent}] {msg}", flush=True)

        if COUNT and sent >= COUNT:
            break

        waited = 0
        while waited < INTERVAL:
            if keyboard.is_pressed("f10"):
                break
            time.sleep(0.1)
            waited += 0.1

    print(f"Done: {sent} messages")


if __name__ == "__main__":
    main()
