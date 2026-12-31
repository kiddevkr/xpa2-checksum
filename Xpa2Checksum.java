// XPA2 checksum (the last 5-digit group). Copyright (c) 2026 KidDev, MIT License.
// https://github.com/kiddevkr/xpa2-checksum
//
//     java Xpa2Checksum.java   # self-test

public class Xpa2Checksum {

	/** body: the digits of all groups, without the ID, the group count and the last group. */
	public static String checksum(String body) {
		int total = 0;
		for (int i = 0; i < body.length(); i += 2) {
			int high = body.charAt(i);
			int low = i + 1 < body.length() ? body.charAt(i + 1) : 0;
			total += high << 8 | low;                    // 16-bit words, high byte first
			total = (total & 0xFFFF) + (total >> 16);    // carry goes back in at the bottom
		}
		return String.format("%05o", total & 0x7FFF);    // low 15 bits as 5 octal digits
	}

	/** message: the whole message from the ID to the last group, separated by spaces. */
	public static boolean messageOk(String message) {
		String[] groups = message.trim().split("\\s+");
		if (groups.length < 4 || !groups[1].matches("\\d{5}")) return false;
		if (Integer.parseInt(groups[1]) != groups.length - 3) return false;
		String body = String.join("", java.util.Arrays.copyOfRange(groups, 2, groups.length - 1));
		return checksum(body).equals(groups[groups.length - 1]);
	}

	public static void main(String[] args) {
		// Printed in the Numbers & Oddities newsletter, issue 350, page 34
		String message = "02844 00016 60400 45312 20590 34046 36277 43165 16614 15953 05930 "
			+ "77944 32904 43982 06458 29868 72314 32227 26447";
		if (!messageOk(message)) throw new AssertionError("message");
		if (!messageOk("02500 00001 00000 10140")) throw new AssertionError("empty message"); // issue 343
		if (!checksum("1234567890").equals("05005")) throw new AssertionError("carry");
		if (messageOk(message.replace("34046", "34047"))) throw new AssertionError("bad message accepted");
		System.out.println("published messages match");
	}
}
