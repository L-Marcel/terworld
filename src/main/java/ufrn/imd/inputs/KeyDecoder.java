package ufrn.imd.inputs;

public class KeyDecoder {
  //@ spec_public
  private final StringBuilder sequence;

  //@ public initially this.sequence.length() == 0;

  //@ public normal_behavior
  //@  ensures this.sequence.length() == 0;
  //@ pure
  public KeyDecoder() {
    this.sequence = new StringBuilder();
  }

  //@ public normal_behavior
  //@  requires 0 <= code <= Character.MAX_VALUE;
  //@  requires 0 <= this.sequence.length() <= Keys.MAX_SEQUENCE_LENGTH;
  //@  ensures 0 <= this.sequence.length() <= Keys.MAX_SEQUENCE_LENGTH;
  //@  ensures code == 3 ==> (\result.code() == 3 && this.sequence.length() == 0);
  //@  assignable this.sequence.chars;
  public Key accept(int code) {
    if (code == 3) {
      this.reset();
      return Key.of(3);
    }

    if (this.sequence.isEmpty()) {
      if (code == 27) {
        this.sequence.append((char) code);
        return Key.none();
      }
      return Key.of(code);
    }

    if (this.sequence.length() == 1 && code != '[') {
      this.reset();
      return Key.of(code);
    }

    this.sequence.append((char) code);
    if (code == 'u') {
      Key key = this.decode();
      this.reset();
      return key;
    }

    if (this.sequence.length() > Keys.MAX_SEQUENCE_LENGTH
      || this.sequence.length() > 2 && code >= '@' && code <= '~')
      this.reset();

    return Key.none();
  }

  //@ private normal_behavior
  //@  requires this.sequence.length() >= 3;
  //@  ensures \result.code() >= -1;
  //@ pure helper
  private Key decode() {
    String body = this.sequence.toString().substring(2, this.sequence.length() - 1);
    int fieldSeparator = findChar(body, ';', 0);

    String codeField = fieldSeparator >= 0 ? body.substring(0, fieldSeparator) : body;
    int codeSeparator = findChar(codeField, ':', 0);
    int code = number(codeSeparator >= 0 ? codeField.substring(0, codeSeparator) : codeField);

    int modifier = 1;
    int event = 1;
    if (fieldSeparator >= 0) {
      int nextFieldSeparator = findChar(body, ';', fieldSeparator + 1);
      String modifierField = nextFieldSeparator >= 0
        ? body.substring(fieldSeparator + 1, nextFieldSeparator)
        : body.substring(fieldSeparator + 1);

      int modifierSeparator = findChar(modifierField, ':', 0);
      if (modifierSeparator >= 0) {
        modifier = number(modifierField.substring(0, modifierSeparator));
        int nextModifierSeparator = findChar(modifierField, ':', modifierSeparator + 1);
        String eventField = nextModifierSeparator >= 0
          ? modifierField.substring(modifierSeparator + 1, nextModifierSeparator)
          : modifierField.substring(modifierSeparator + 1);
        event = number(eventField);
      } else {
        modifier = number(modifierField);
      }
    }

    if (modifier < 1)
      return Key.none();

    if (code == 'c' && ((modifier - 1) & 4) != 0)
      code = 3;

    KeyEvent type = switch (event) {
      case 1 -> KeyEvent.PRESS;
      case 2 -> KeyEvent.REPEAT;
      case 3 -> KeyEvent.RELEASE;
      default -> KeyEvent.TEXT;
    };

    return code < 0 || event < 1 || event > 3 ? Key.none() : new Key(code, type);
  }

  //@ private normal_behavior
  //@  requires 0 <= start <= value.length();
  //@  ensures \result == -1 || start <= \result < value.length();
  //@ pure
  private static int findChar(String value, char target, int start) {
    //@ loop_invariant start <= i <= value.length();
    //@ loop_assignable i;
    //@ decreases value.length() - i;
    for (int i = start; i < value.length(); i++) {
      if (value.charAt(i) == target)
        return i;
    }

    return -1;
  }

  //@ private normal_behavior
  //@  ensures \result >= -1;
  //@  ensures value.isEmpty() ==> \result == -1;
  //@ pure
  private static int number(String value) {
    if (value.isEmpty())
      return -1;

    int result = 0;
    //@ loop_invariant 0 <= i <= value.length();
    //@ loop_invariant 0 <= result <= 1_000_009;
    //@ loop_assignable i, result;
    //@ decreases value.length() - i;
    for (int i = 0; i < value.length(); i++) {
      char digit = value.charAt(i);
      if (digit < '0' || digit > '9' || result > 100_000)
        return -1;
      result = result * 10 + digit - '0';
    }

    return result;
  }

  //@ public normal_behavior
  //@  ensures this.sequence.length() == 0;
  //@  assignable this.sequence.chars;
  public void reset() {
    this.sequence.setLength(0);
  }
}
