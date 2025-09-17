lexer grammar DecaLexer;

options {
   language=Java;
   superClass = AbstractDecaLexer;
}

//mots réservés 
ASM : 'asm';
CLASS : 'class';
EXTENDS : 'extends';
ELSE : 'else';
FALSE : 'false';
IF : 'if';
INSTANCEOF : 'instanceof';
NEW : 'new';
NULL :'null';
READINT : 'readInt';
READFLOAT : 'readFloat';
PRINT : 'print';
PRINTLN : 'println';
PRINTLNX : 'printlnx';
PRINTX : 'printx';
PROTECTED : 'protected';
RETURN : 'return';
THIS : 'this';
TRUE : 'true';
WHILE : 'while';

//symboles spéciaux 
OBRACE      : '{';
CBRACE      : '}';
OPARENT     : '(';
CPARENT     : ')';
SEMI        : ';';
COMMA       : ',';
DOT         : '.';
PLUS        : '+';
MINUS       : '-';
TIMES       : '*';
SLASH       : '/';
PERCENT     : '%';
EQUALS      : '=';
EQEQ        : '==';
NEQ         : '!=';
LEQ         : '<=';
GEQ         : '>=';
LT          : '<';
GT          : '>';
AND         : '&&';
OR          : '||';
EXCLAM      : '!';
OBRACKET : '[';
CBRACKET : ']';

//identificateurs
fragment DIGIT : '0' .. '9';
fragment LETTER: 'a' .. 'z' | 'A' .. 'Z';
IDENT : (LETTER | '$' | '_')(LETTER | DIGIT | '$' | '_')*;



//entiers
fragment POSITIVE_DIGIT : '1'..'9';
INT : '0' | POSITIVE_DIGIT DIGIT*;

//Float 
fragment NUM : DIGIT+; 
fragment SIGN : ('+' | '-')?;
fragment EXP : ('E' | 'e') SIGN NUM; 
fragment DEC : NUM '.' NUM; 
fragment FLOATDEC : (DEC | DEC EXP) ('F' | 'f')?; 
fragment DIGITHEX : DIGIT | 'A'..'F' | 'a'..'f'; 
fragment NUMHEX : DIGITHEX+; 
fragment FLOATHEX : ('0x' | '0X') NUMHEX '.' NUMHEX ('P' | 'p') SIGN NUM ('F' | 'f')?; 
FLOAT : FLOATDEC | FLOATHEX; 

//chaine de caractères
fragment EOL : '\n';
fragment STRING_CAR : ~('"' | '\\' | '\n');
STRING : '"' (STRING_CAR | '\\"' | '\\\\')* '"';
MULTI_LINE_STRING : '"' (STRING_CAR | EOL | '\\"' | '\\\\')* '"';

// Séparateurs
SEP : (' ' | '\t' | '\r' | '\n') {skip();}; 
SINGLE_LINE_COMMENT : '//'(.*?)('\n') {skip();};
MULTI_LINE_COMMENT : '/*' .*? '*/' {skip();};

// Includes
fragment FILENAME : (LETTER | DIGIT | '.' | '-' | '_')+;
INCLUDE : '#include' (' ')* '"' FILENAME '"' {super.doInclude(getText());}; 