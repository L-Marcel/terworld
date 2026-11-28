package ufrn.imd.inputs;

public record Key(
  int code,
  KeyEvent event
) {
  //@ public normal_behavior
  //@ ensures this.code == code;
  //@ ensures this.event == event;
  //@ pure
  public Key {}

  //@ public normal_behavior
  //@ ensures this.code == code;
  //@ ensures this.event == KeyEvent.TEXT;
  //@ pure
  public Key(int code) {
    this(code, KeyEvent.TEXT);
  }

  //@ public normal_behavior
  //@ ensures \result != null;
  //@ ensures \result.code == -1;
  //@ ensures \result.event == KeyEvent.TEXT;
  //@ pure
  public static Key none() {
    return new Key(-1);
  }

  //@ public normal_behavior
  //@ ensures \result != null; 
  //@ ensures \result.code == code;
  //@ ensures \result.event == KeyEvent.TEXT;
  //@ pure
  public static Key of(int code) {
    return new Key(code);
  }

  //@ public normal_behavior
  //@ ensures \result != null; 
  //@ ensures \result.code == (int) character;
  //@ ensures \result.event == KeyEvent.TEXT;
  //@ pure
  public static Key of(char character) {
    return new Key(
      (int) character
    );
  }

  //@ public normal_behavior
  //@ ensures \result == (this.code == (int) character);
  //@ pure
  public boolean is(char character) {
    return this.is((int) character);
  }

  //@ public normal_behavior
  //@ ensures \result == (this.code == code);
  //@ pure
  public boolean is(int code) {
    return this.code == code;
  }

  //@ public normal_behavior
  //@ ensures \result == Keys.VALIDS.contains(this.code);
  //@ pure
  public boolean isValid() {
    return Keys.VALIDS.contains(this.code);
  }

  /*
  TÁ DANDO ERRO NO toString. TEM ISSUE ABERTA NO OPENJML SOBRE ISSO. ACHO QUE É BUG MESMO.
  https://github.com/OpenJML/OpenJML/issues/1010?utm_source=chatgpt.com 
  */
  @Override
  public String toString() {
    if (code == -1)
      return "Key(none)";
    return "Key(" + code + ")";
  }
}
