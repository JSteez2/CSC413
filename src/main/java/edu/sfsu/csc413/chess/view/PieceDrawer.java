package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Draws a chess piece as a picture of that piece: a pawn, rook, knight,
 * bishop, queen or king.
 *
 * <p>Every shape is designed on a 100 by 100 grid and then scaled to the
 * square's size, so the pieces look the same at any board size. It uses only
 * Java's own drawing, not a font, so it looks the same on every computer.
 */
final class PieceDrawer {

    private static final Color WHITE_PIECE_FILL = new Color(250, 250, 245);
    private static final Color BLACK_PIECE_FILL = new Color(40, 40, 40);
    private static final Color PIECE_OUTLINE = new Color(20, 20, 20);

    private PieceDrawer() {
    }

    /** Draws {@code pieceToDraw} filling the square whose top-left corner is (squareLeft, squareTop). */
    static void draw(Graphics2D graphics, Piece pieceToDraw, int squareLeft, int squareTop, int squareSize) {
        Graphics2D pieceGraphics = (Graphics2D) graphics.create();
        pieceGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pieceGraphics.translate(squareLeft, squareTop);
        pieceGraphics.scale(squareSize / 100.0, squareSize / 100.0);
        // From here on, (0, 0) is the square's top-left corner and (100, 100) its bottom-right.

        boolean pieceIsWhite = pieceToDraw.color() == edu.sfsu.csc413.chess.model.Color.WHITE;
        Color fillColor;
        Color detailColor;
        if (pieceIsWhite) {
            fillColor = WHITE_PIECE_FILL;
            detailColor = PIECE_OUTLINE;
        } else {
            fillColor = BLACK_PIECE_FILL;
            detailColor = WHITE_PIECE_FILL;
        }

        pieceGraphics.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Shape pieceOutlinePart : outlineParts(pieceToDraw.type())) {
            pieceGraphics.setColor(fillColor);
            pieceGraphics.fill(pieceOutlinePart);
            pieceGraphics.setColor(PIECE_OUTLINE);
            pieceGraphics.draw(pieceOutlinePart);
        }

        pieceGraphics.setColor(detailColor);
        pieceGraphics.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        drawDetails(pieceGraphics, pieceToDraw.type());
        pieceGraphics.dispose();
    }

    /** The filled shapes that make up a piece, back to front, on the 100 by 100 grid. */
    private static List<Shape> outlineParts(PieceType typeToShape) {
        List<Shape> shapeParts = new ArrayList<>();
        Shape pieceBase = new RoundRectangle2D.Double(22, 80, 56, 10, 4, 4);

        if (typeToShape == PieceType.PAWN) {
            Path2D pawnBody = new Path2D.Double();
            pawnBody.moveTo(38, 46);
            pawnBody.lineTo(62, 46);
            pawnBody.lineTo(70, 80);
            pawnBody.lineTo(30, 80);
            pawnBody.closePath();
            shapeParts.add(pawnBody);
            shapeParts.add(new RoundRectangle2D.Double(33, 42, 34, 8, 6, 6));
            shapeParts.add(new Ellipse2D.Double(37, 18, 26, 26));
            shapeParts.add(pieceBase);

        } else if (typeToShape == PieceType.ROOK) {
            shapeParts.add(new Rectangle2D.Double(32, 36, 36, 44));
            Path2D rookTop = new Path2D.Double();
            rookTop.moveTo(24, 16);
            rookTop.lineTo(34, 16);
            rookTop.lineTo(34, 24);
            rookTop.lineTo(44, 24);
            rookTop.lineTo(44, 16);
            rookTop.lineTo(56, 16);
            rookTop.lineTo(56, 24);
            rookTop.lineTo(66, 24);
            rookTop.lineTo(66, 16);
            rookTop.lineTo(76, 16);
            rookTop.lineTo(76, 36);
            rookTop.lineTo(24, 36);
            rookTop.closePath();
            shapeParts.add(rookTop);
            shapeParts.add(pieceBase);

        } else if (typeToShape == PieceType.KNIGHT) {
            Path2D horseHead = new Path2D.Double();
            horseHead.moveTo(32, 80);
            horseHead.lineTo(36, 62);
            horseHead.lineTo(46, 48);
            horseHead.lineTo(32, 52);
            horseHead.lineTo(24, 46);
            horseHead.lineTo(28, 34);
            horseHead.lineTo(42, 20);
            horseHead.lineTo(46, 10);
            horseHead.lineTo(52, 17);
            horseHead.lineTo(62, 20);
            horseHead.lineTo(72, 36);
            horseHead.lineTo(74, 58);
            horseHead.lineTo(70, 80);
            horseHead.closePath();
            shapeParts.add(horseHead);
            shapeParts.add(pieceBase);

        } else if (typeToShape == PieceType.BISHOP) {
            Path2D bishopBody = new Path2D.Double();
            bishopBody.moveTo(42, 62);
            bishopBody.lineTo(58, 62);
            bishopBody.lineTo(66, 80);
            bishopBody.lineTo(34, 80);
            bishopBody.closePath();
            shapeParts.add(bishopBody);
            shapeParts.add(new Ellipse2D.Double(35, 22, 30, 42));
            shapeParts.add(new Ellipse2D.Double(45, 11, 10, 10));
            shapeParts.add(pieceBase);

        } else if (typeToShape == PieceType.QUEEN) {
            Path2D queenCrown = new Path2D.Double();
            queenCrown.moveTo(28, 72);
            queenCrown.lineTo(18, 28);
            queenCrown.lineTo(36, 50);
            queenCrown.lineTo(41, 20);
            queenCrown.lineTo(50, 46);
            queenCrown.lineTo(59, 20);
            queenCrown.lineTo(64, 50);
            queenCrown.lineTo(82, 28);
            queenCrown.lineTo(72, 72);
            queenCrown.closePath();
            shapeParts.add(queenCrown);
            shapeParts.add(new RoundRectangle2D.Double(26, 70, 48, 10, 4, 4));
            shapeParts.add(new Ellipse2D.Double(14, 22, 9, 9));
            shapeParts.add(new Ellipse2D.Double(36.5, 13, 9, 9));
            shapeParts.add(new Ellipse2D.Double(54.5, 13, 9, 9));
            shapeParts.add(new Ellipse2D.Double(77, 22, 9, 9));
            shapeParts.add(pieceBase);

        } else if (typeToShape == PieceType.KING) {
            shapeParts.add(new Rectangle2D.Double(47, 8, 6, 26));
            shapeParts.add(new Rectangle2D.Double(40, 14, 20, 6));
            Path2D kingCrown = new Path2D.Double();
            kingCrown.moveTo(28, 72);
            kingCrown.lineTo(20, 42);
            kingCrown.lineTo(38, 48);
            kingCrown.lineTo(50, 32);
            kingCrown.lineTo(62, 48);
            kingCrown.lineTo(80, 42);
            kingCrown.lineTo(72, 72);
            kingCrown.closePath();
            shapeParts.add(kingCrown);
            shapeParts.add(new RoundRectangle2D.Double(26, 70, 48, 10, 4, 4));
            shapeParts.add(pieceBase);
        }
        return shapeParts;
    }

    /** Small lines drawn on top, in a colour that shows against the piece: the bishop's slit, the knight's eye. */
    private static void drawDetails(Graphics2D detailGraphics, PieceType typeWithDetails) {
        if (typeWithDetails == PieceType.BISHOP) {
            Path2D bishopSlit = new Path2D.Double();
            bishopSlit.moveTo(54, 32);
            bishopSlit.lineTo(46, 46);
            detailGraphics.draw(bishopSlit);
        } else if (typeWithDetails == PieceType.KNIGHT) {
            detailGraphics.fill(new Ellipse2D.Double(45, 27, 5, 5));
        } else if (typeWithDetails == PieceType.ROOK) {
            Path2D rookBrickLine = new Path2D.Double();
            rookBrickLine.moveTo(34, 52);
            rookBrickLine.lineTo(66, 52);
            detailGraphics.draw(rookBrickLine);
        }
    }
}
