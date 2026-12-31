# XPA2 checksum, partly solved

<p align="center">
  <a href="https://github.com/kiddevkr/xpa2-checksum/actions/workflows/tests.yml"><img src="https://github.com/kiddevkr/xpa2-checksum/actions/workflows/tests.yml/badge.svg" alt="tests"></a>
  <img src="https://img.shields.io/badge/python-3-3776ab?logo=python&logoColor=white" alt="Python 3">
  <img src="https://img.shields.io/badge/java-11%2B-e76f00" alt="Java 11 or newer">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-8250df" alt="MIT license"></a>
</p>

<p align="center">
  <b>KidDev</b> ·
  <a href="https://kiddev.kr">kiddev.kr</a> ·
  <a href="https://github.com/kiddevkr">GitHub</a> ·
  <a href="https://www.youtube.com/@kiddevkr">YouTube</a>
</p>

XPA2 is a digital shortwave mode that sends messages as 5-digit groups. The last group is a checksum over the message body. The [XPA2 pages](https://priyom.org/number-stations/digital/xpa2) on priyom.org do not explain that group (read on 31 December 2026).

It is the sum used by the internet checksum (RFC 1071), without the final inversion:

1. Take the body: every group after the ID and the group count, up to the last group. Leave out the spaces.
2. Read the digits as ASCII bytes, two at a time, as 16-bit words, high byte first. If the number of digits is odd, add one zero byte at the end.
3. Add the words. Whatever goes over 16 bits is added back in at the bottom.
4. Keep the low 15 bits and write them as 5 octal digits.

The empty message shows the whole thing:

```
body    0  0    0  0    0
bytes   30 30   30 30   30 00
sum     3030 + 3030 + 3000 = 9060
15 bits 1060 (hex) = 10140 (octal)   ->   00001 00000 10140
```

With two groups you can also see the byte order and the carry. The first digit of each pair is the high byte:

```
body    12345 67890
words   3132 + 3334 + 3536 + 3738 + 3930 = 10A04
carry   0A04 + 1 = 0A05
15 bits 0A05 (hex) = 05005 (octal)
```

That is also why the last group never contains an 8 or a 9.

[한국어 설명](README.ko.md)

## Use it

No dependencies. Take the file you need:

- Java: [`Xpa2Checksum.java`](Xpa2Checksum.java), with `checksum` and `messageOk`
- Python: [`xpa2_checksum.py`](xpa2_checksum.py), with `checksum` and `message_ok`

Both run a self-test on two messages printed in the [Numbers & Oddities](https://www.numbersoddities.nl/) newsletter:

```
java Xpa2Checksum.java
python xpa2_checksum.py
```

## How it was checked

- **My recordings, December 2026:** all 51 complete copies match. They contain 20 different messages, 13 of them empty.
- **Newsletters:** I took 82 complete copies of messages from twelve issues of Numbers & Oddities and ENIGMA 2000. 45 match and 37 do not. For 2 of the 37, another issue has a copy that does match. Of the other 35, 14 match after changing a single digit. With random checksums that would happen for about 0.1% of them, so these look like copy errors. I cannot explain the remaining 21.
- The Java and Python versions give the same result on 5,000 random messages.

## Limits

- One wrong digit is always caught. Two swapped groups often are not: if they are an even number of places apart, the sum stays the same.
- **Older empty messages are still open.** Many of them end in other values, such as the `34663` on priyom.org, and this formula does not give those. Adding the ID and the group count, plus three separator bytes that sum to 135, gives 82 of the 98 I found. Something is still missing there.
- It does not decrypt anything.

## Credits

Thanks to linkfanel (Priyom.org) for pointing me to the newsletters, and to everyone who logged these messages. The older empty messages printed there gave the pattern away.

Found by **KidDev** together with AI, December 2026. See also [f06-ecc](https://github.com/kiddevkr/f06-ecc) and [f01-checksum](https://github.com/kiddevkr/f01-checksum).

MIT License: use it anywhere, just keep the name.
