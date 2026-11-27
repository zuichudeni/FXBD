package com.xx.UI.complex.textArea.view.dataFormat.example.json;

import com.xx.UI.complex.textArea.view.dataFormat.analyse.Token;
import com.xx.UI.complex.textArea.view.dataFormat.example.json.imp.BlockEnumJson;
import com.xx.UI.complex.textArea.view.dataFormat.example.json.lexer.JSONLexer;
import com.xx.antlr.Json.parser.JSONBaseListener;
import com.xx.antlr.Json.parser.JSONParser;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class BDJsonListener extends JSONBaseListener {
    private final ArrayList<Token<BlockEnumJson>> rootTokens;
    private final Set<TerminalNode> keyNodes = new HashSet<>();

    public BDJsonListener(ArrayList<Token<BlockEnumJson>> rootTokens) {
        this.rootTokens = rootTokens;
    }

    @Override
    public void enterPair(JSONParser.PairContext ctx) {
        // 标记这个键值对中的 STRING 作为键
        if (ctx.STRING() != null) {
            keyNodes.add(ctx.STRING());
        }
        super.enterPair(ctx);
    }

    @Override
    public void visitTerminal(TerminalNode node) {
        // 词法 token 已经覆盖了字符串/标点/数字；这里只补充“键”这一语义信息，
        // 避免同一 terminal 被收集两次后在 BDTokenEntryList 中重复切片。
        if (node.getSymbol().getType() == JSONLexer.STRING && keyNodes.contains(node)) {
            rootTokens.add(Token.transform(node.getSymbol(), BlockEnumJson.KEY, node.getText()));
        }
    }

    @Override
    public void exitPair(JSONParser.PairContext ctx) {
        // 处理完键值对后，移除已处理的键
        if (ctx.STRING() != null) {
            keyNodes.remove(ctx.STRING());
        }
        super.exitPair(ctx);
    }
}