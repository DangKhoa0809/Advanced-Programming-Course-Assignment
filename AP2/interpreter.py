from __future__ import annotations

from dataclasses import dataclass

from ifp_ast import CHARS_DECODED, TBinOp, TBool, TIf, TInt, TLam, TString, TUnOp, TVar, Term
from printer import encode_string, to_base94


MAX_STEPS = 10_000_000


class InterpreterError(Exception):
    pass


class BetaReductionLimit(InterpreterError):
    pass


class ScopeError(InterpreterError):
    pass


class TypeError_(InterpreterError):
    pass


class ArithmeticError_(InterpreterError):
    pass


class UnknownUnOp(InterpreterError):
    def __init__(self, op: str):
        super().__init__(f"Unknown unary operator: {op}")
        self.op = op


class UnknownBinOp(InterpreterError):
    def __init__(self, op: str):
        super().__init__(f"Unknown binary operator: {op}")
        self.op = op


@dataclass
class VInt:
    value: int


@dataclass
class VBool:
    value: bool


@dataclass
class VString:
    value: str


@dataclass
class VClosure:
    var: int
    body: Term
    env: dict[int, "Thunk"]


Value = VInt | VBool | VString | VClosure


@dataclass
class Thunk:
    kind: str
    value: Value | None = None
    steps: int = 0
    term: Term | None = None
    env: dict[int, "Thunk"] | None = None


def _to_term(v: Value) -> Term:
    if isinstance(v, VInt):
        return TInt(v.value)
    if isinstance(v, VBool):
        return TBool(v.value)
    if isinstance(v, VString):
        return TString(v.value)
    if isinstance(v, VClosure):
        return TLam(v.var, v.body)
    raise TypeError(f"Unknown value type: {type(v).__name__}")


def _expect_int(v: Value) -> int:
    if not isinstance(v, VInt):
        raise TypeError_()
    return v.value


def _expect_bool(v: Value) -> bool:
    if not isinstance(v, VBool):
        raise TypeError_()
    return v.value


def _expect_string(v: Value) -> str:
    if not isinstance(v, VString):
        raise TypeError_()
    return v.value


def _trunc_div(a: int, b: int) -> int:
    if b == 0:
        raise ArithmeticError_()
    sign = -1 if (a < 0) ^ (b < 0) else 1
    return sign * (abs(a) // abs(b))


def _trunc_mod(a: int, b: int) -> int:
    if b == 0:
        raise ArithmeticError_()
    return a - _trunc_div(a, b) * b


def _expect_slice_count(v: Value) -> int:
    return _expect_int(v)


def _string_to_int(value: str) -> int:
    encoded = encode_string(value)
    out = 0
    for ch in encoded:
        out = out * 94 + (ord(ch) - 33)
    return out


def _int_to_string(value: int) -> str:
    encoded = to_base94(value)
    if encoded is None:
        raise ArithmeticError_()
    return "".join(CHARS_DECODED[ord(ch) - 33] for ch in encoded)


def interpret(check_max: bool, term: Term) -> tuple[Term, int]:
    steps = 0

    def bump_beta() -> None:
        nonlocal steps
        steps += 1
        if check_max and steps > MAX_STEPS:
            raise BetaReductionLimit()

    def force(thunk: Thunk) -> Value:
        if thunk.kind == "value":
            if thunk.value is None:
                raise InterpreterError("Corrupted thunk value")
            return thunk.value

        if thunk.kind not in {"lazy", "thunk"}:
            raise InterpreterError(f"Unknown thunk kind: {thunk.kind}")
        if thunk.term is None or thunk.env is None:
            raise InterpreterError("Corrupted lazy thunk")

        # Assignment tests count beta-reduction using call-by-name semantics,
        # so delayed arguments must be re-evaluated on every variable access.
        return eval_term(thunk.term, thunk.env)

    def eval_term(t: Term, env: dict[int, Thunk]) -> Value:
        if isinstance(t, TInt):
            return VInt(t.value)

        if isinstance(t, TString):
            return VString(t.value)

        if isinstance(t, TBool):
            return VBool(t.value)

        if isinstance(t, TLam):
            return VClosure(t.var, t.body, env.copy())

        if isinstance(t, TVar):
            thunk = env.get(t.value)
            if thunk is None:
                raise ScopeError()
            return force(thunk)

        if isinstance(t, TIf):
            cond = eval_term(t.cond, env)
            branch = t.true_branch if _expect_bool(cond) else t.false_branch
            return eval_term(branch, env)

        if isinstance(t, TUnOp):
            value = eval_term(t.term, env)

            if t.op == "-":
                return VInt(-_expect_int(value))
            if t.op == "!":
                return VBool(not _expect_bool(value))
            if t.op == "#":
                return VInt(_string_to_int(_expect_string(value)))
            if t.op == "$":
                return VString(_int_to_string(_expect_int(value)))
            raise UnknownUnOp(t.op)

        if isinstance(t, TBinOp):
            if t.op == "$":
                bump_beta()
                fn = eval_term(t.left, env)
                if not isinstance(fn, VClosure):
                    raise TypeError_()
                new_env = fn.env.copy()
                new_env[fn.var] = Thunk("lazy", term=t.right, env=env.copy())
                return eval_term(fn.body, new_env)

            left = eval_term(t.left, env)
            right = eval_term(t.right, env)

            if t.op == "+":
                return VInt(_expect_int(left) + _expect_int(right))
            if t.op == "-":
                return VInt(_expect_int(left) - _expect_int(right))
            if t.op == "*":
                return VInt(_expect_int(left) * _expect_int(right))
            if t.op == "/":
                return VInt(_trunc_div(_expect_int(left), _expect_int(right)))
            if t.op == "%":
                return VInt(_trunc_mod(_expect_int(left), _expect_int(right)))
            if t.op == "<":
                return VBool(_expect_int(left) < _expect_int(right))
            if t.op == ">":
                return VBool(_expect_int(left) > _expect_int(right))
            if t.op == "=":
                if type(left) is not type(right):
                    raise TypeError_()
                if isinstance(left, VInt):
                    return VBool(left.value == right.value)
                if isinstance(left, VString):
                    return VBool(left.value == right.value)
                if isinstance(left, VBool):
                    return VBool(left.value == right.value)
                raise TypeError_()
            if t.op == "|":
                return VBool(_expect_bool(left) or _expect_bool(right))
            if t.op == "&":
                return VBool(_expect_bool(left) and _expect_bool(right))
            if t.op == ".":
                return VString(_expect_string(left) + _expect_string(right))
            if t.op == "T":
                string = _expect_string(right)
                count = _expect_slice_count(left)
                return VString(string[:count])
            if t.op == "D":
                string = _expect_string(right)
                count = _expect_slice_count(left)
                return VString(string[count:])
            raise UnknownBinOp(t.op)

        raise TypeError(f"Unknown term type: {type(t).__name__}")

    result = eval_term(term, {})
    return _to_term(result), steps
