package text_color_format;

import java.util.Scanner;

public class Main {

//Пример работы с перечислением

	public static void main(String[] args) {
		//Пример форматов текста
		System.out.println(AnsiColors.viewColors());
		
		//Пример использования
		System.out.println(
				AnsiColors.BACKGROUND_GREEN.value+
				"Привет, мир!"
				+AnsiColors.RESET.value);
		System.out.println(
				AnsiColors.BACKGROUND_GREEN.value+
				AnsiColors.RED.value+
				"Привет, мир!");
		
		System.out.println(AnsiColors.RESET.value+AnsiColors.INVISIBLE_TEXT.value);
		
		Scanner sc = new Scanner(System.in);
		String input = sc.nextLine();
		System.out.println(AnsiColors.RESET.value+input);
	}
}
