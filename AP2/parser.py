from __future__ import annotations

from dataclasses import dataclass

from ifp_ast import (
    CHARS,
    CHARS_DECODED,
    TBinOp,
    TBool,
    TIf,
    TInt,
    TLam,
    TString,
    TUnOp,
    TVar,
    Term,
)


@dataclass(frozen=True)
class ParseError(Exception):
    kind: str
    index: int | None = None
    ch: str | None = None

    def __str__(self) -> str:
        if self.kind == "UnexpectedChar":
            return f"UnexpectedChar({self.ch!r}, {self.index})"
        if self.kind == "UnusedInput":
            return f"UnusedInput({self.index})"
        return "UnexpectedEOF"


_DECODE_MAP = {src: dst for src, dst in zip(CHARS, CHARS_DECODED)}


def _is_separator(ch: str) -> bool:
    return ch == " "


def _is_operator_char(ch: str) -> bool:
    return ch in CHARS


def _skip_ws(inp: str, index: int) -> int:
    while index < len(inp) and _is_separator(inp[index]):
        index += 1
    return index


def _decode_base94(token: str, start_index: int) -> int:
    if not token:
        raise ParseError("UnexpectedEOF")

    value = 0
    for offset, ch in enumerate(token):
        if ch not in CHARS:
            raise ParseError("UnexpectedChar", start_index + offset, ch)
        value = value * 94 + (ord(ch) - 33)
    return value


def _decode_string(token: str, start_index: int) -> str:
    out: list[str] = []
    for offset, ch in enumerate(token):
        if ch not in _DECODE_MAP:
            raise ParseError("UnexpectedChar", start_index + offset, ch)
        out.append(_DECODE_MAP[ch])
    return "".join(out)


def _read_token(inp: str, index: int) -> tuple[str, int]:
    start = index
    while index < len(inp) and not _is_separator(inp[index]):
        index += 1
    return inp[start:index], index


def _read_required_token(inp: str, index: int) -> tuple[str, int]:
    if index >= len(inp):
        raise ParseError("UnexpectedEOF")
    if _is_separator(inp[index]):
        raise ParseError("UnexpectedChar", index, inp[index])
    return _read_token(inp, index)


def _read_string_token(inp: str, index: int, *, strict: bool) -> tuple[str, int]:
    if index >= len(inp):
        return "", index
    if _is_separator(inp[index]):
        return "", index
    return _read_token(inp, index)


def _read_operator(inp: str, index: int, *, strict: bool) -> tuple[str, int]:
    if index >= len(inp):
        raise ParseError("UnexpectedEOF")

    op = inp[index]
    if strict:
        if op not in CHARS:
            raise ParseError("UnexpectedChar", index, op)
    elif not _is_operator_char(op):
        raise ParseError("UnexpectedChar", index, op)
    return op, index + 1


def _require_token_boundary(inp: str, index: int) -> None:
    if index < len(inp) and not _is_separator(inp[index]):
        raise ParseError("UnexpectedChar", index, inp[index])


def _parse_delimited_term(inp: str, index: int, *, strict: bool) -> tuple[Term, int]:
    if index >= len(inp):
        raise ParseError("UnexpectedEOF")
    if not _is_separator(inp[index]):
        raise ParseError("UnexpectedChar", index, inp[index])

    next_index = index + 1
    if next_index >= len(inp):
        raise ParseError("UnexpectedEOF")
    if _is_separator(inp[next_index]):
        raise ParseError("UnexpectedChar", next_index, inp[next_index])

    return _parse_term(inp, next_index, strict=strict)


def _parse_term(inp: str, index: int, *, strict: bool) -> tuple[Term, int]:
    index = _skip_ws(inp, index)
    if index >= len(inp):
        raise ParseError("UnexpectedEOF")

    ch = inp[index]

    if ch == "T":
        if strict:
            _require_token_boundary(inp, index + 1)
        return TBool(True), index + 1
    if ch == "F":
        if strict:
            _require_token_boundary(inp, index + 1)
        return TBool(False), index + 1

    if ch == "I":
        token, next_index = _read_required_token(inp, index + 1)
        return TInt(_decode_base94(token, index + 1)), next_index

    if ch == "S":
        token, next_index = _read_string_token(inp, index + 1, strict=strict)
        return TString(_decode_string(token, index + 1)), next_index

    if ch == "v":
        token, next_index = _read_required_token(inp, index + 1)
        return TVar(_decode_base94(token, index + 1)), next_index

    if ch == "L":
        token, next_index = _read_required_token(inp, index + 1)
        var = _decode_base94(token, index + 1)
        body, end_index = _parse_delimited_term(inp, next_index, strict=strict)
        return TLam(var, body), end_index

    if ch == "U":
        op, next_token_index = _read_operator(inp, index + 1, strict=strict)
        if strict:
            _require_token_boundary(inp, next_token_index)
        term, next_index = _parse_delimited_term(inp, next_token_index, strict=strict)
        return TUnOp(op, term), next_index

    if ch == "B":
        op, next_token_index = _read_operator(inp, index + 1, strict=strict)
        if strict:
            _require_token_boundary(inp, next_token_index)
        left, next_index = _parse_delimited_term(inp, next_token_index, strict=strict)
        right, end_index = _parse_delimited_term(inp, next_index, strict=strict)
        return TBinOp(left, op, right), end_index

    if ch == "?":
        if strict:
            _require_token_boundary(inp, index + 1)
        cond, next_index = _parse_delimited_term(inp, index + 1, strict=strict)
        true_branch, next_index = _parse_delimited_term(inp, next_index, strict=strict)
        false_branch, end_index = _parse_delimited_term(inp, next_index, strict=strict)
        return TIf(cond, true_branch, false_branch), end_index

    raise ParseError("UnexpectedChar", index, ch)


def p_term(inp: str, *, strict: bool = False) -> Term:
    start_index = _skip_ws(inp, 0)
    term, index = _parse_term(inp, start_index, strict=strict)
    if index < len(inp):
        end_index = _skip_ws(inp, index)
        if end_index != len(inp):
            raise ParseError("UnusedInput", index)
    return term
