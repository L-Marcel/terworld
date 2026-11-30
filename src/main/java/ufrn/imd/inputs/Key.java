package ufrn.imd.inputs;

public record Key(
  int code,
  KeyEvent event
) {
  public Key {}

  public Key(int code) {
    this(code, KeyEvent.TEXT);
  }

  public static Key none() {
    return new Key(-1);
  }

  public static Key of(int code) {
    return new Key(code);
  }

  public static Key of(char character) {
    return new Key(
      (int) character
    );
  }

  public boolean is(char character) {
    return this.is((int) character);
  }

  public boolean is(int code) {
    return this.code == code;
  }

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
