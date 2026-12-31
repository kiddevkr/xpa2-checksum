"""XPA2 checksum (the last 5-digit group). Copyright (c) 2026 KidDev, MIT License.
https://github.com/kiddevkr/xpa2-checksum

No dependencies.

    python xpa2_checksum.py   # self-test
"""


def checksum(body):
    """body: list of 5-digit groups, without the ID, the group count and the last group."""
    data = "".join(body).encode("ascii")
    if len(data) % 2:
        data += b"\0"
    total = 0
    for i in range(0, len(data), 2):
        total += data[i] << 8 | data[i + 1]      # 16-bit words, high byte first
        total = (total & 0xFFFF) + (total >> 16)  # carry goes back in at the bottom
    return format(total & 0x7FFF, "05o")          # low 15 bits as 5 octal digits


def message_ok(groups):
    """groups: the whole message, from the ID to the last group."""
    return len(groups) >= 4 and int(groups[1]) == len(groups) - 3 and checksum(groups[2:-1]) == groups[-1]


if __name__ == "__main__":
    # Printed in the Numbers & Oddities newsletter, issue 350, page 34
    message = ("02844 00016 60400 45312 20590 34046 36277 43165 16614 15953 05930 "
               "77944 32904 43982 06458 29868 72314 32227 26447").split()
    assert message_ok(message)
    assert message_ok("02500 00001 00000 10140".split())   # empty message, issue 343
    assert checksum(["12345", "67890"]) == "05005"
    assert not message_ok(message[:5] + ["34047"] + message[6:])
    print("published messages match")
