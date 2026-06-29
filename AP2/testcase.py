"""Minimal local tests used to mirror selected system cases."""

from ifp_ast import TBinOp, TBool, TInt, TString
from interpreter import (
    ArithmeticError_,
    BetaReductionLimit,
    InterpreterError,
    ScopeError,
    TypeError_,
    UnknownBinOp,
    UnknownUnOp,
    interpret,
)
from parser import ParseError, p_term
from printer import pp_term


def run_parser(program: str) -> str:
    try:
        return pp_term(p_term(program))
    except ParseError as exc:
        return str(exc)


def run_interpreter(program: str) -> tuple[str, int]:
    try:
        result, steps = interpret(False, p_term(program))
        return pp_term(result), steps
    except ParseError as exc:
        return str(exc), -1
    except BetaReductionLimit:
        return "BetaReductionLimit", -1
    except ScopeError:
        return "ScopeError", -1
    except TypeError_:
        return "TypeError", -1
    except ArithmeticError_:
        return "ArithmeticError", -1
    except UnknownUnOp as exc:
        return f"UnknownUnOp({exc.op})", -1
    except UnknownBinOp as exc:
        return f"UnknownBinOp({exc.op})", -1
    except InterpreterError:
        return "InterpreterError", -1


def test_063() -> None:
    program = "I! !"
    assert run_parser(program) == "UnusedInput(2)"


def test_076() -> None:
    program = "S "
    assert run_parser(program) == pp_term(TString(""))


def test_090() -> None:
    program = "  B< I$ I#   "
    assert run_parser(program) == pp_term(TBinOp(TInt(3), "<", TInt(2)))


def test_150() -> None:
    program = "U$ I!"
    assert run_interpreter(program) == (pp_term(TString("a")), 0)


def test_202() -> None:
    program = "B= T F"
    assert run_interpreter(program) == (pp_term(TBool(False)), 0)


def test_212() -> None:
    program = 'BT U- I" S4%34'
    assert run_interpreter(program) == (pp_term(TString("tes")), 0)


def test_254() -> None:
    program = "U!  T"
    assert run_parser(program) == "UnexpectedChar(' ', 3)"


def test_255() -> None:
    program = "  U!  T   "
    assert run_parser(program) == "UnexpectedChar(' ', 5)"
