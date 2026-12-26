package novelhub.data;

import novelhub.model.Novel;

import java.io.IOException;
import java.util.List;

/** The screens only know this interface, so storage can change without touching the UI. */
public interface NovelRepository {
    List<Novel> findAll();

    Novel findById(String id);

    String readChapter(Novel novel, int index) throws IOException;

    Novel create(String title, String author, String tags, String owner) throws IOException;

    void saveDetails(Novel novel) throws IOException;

    /** An index equal to the chapter count adds a new chapter. */
    void saveChapter(Novel novel, int index, String title, String text) throws IOException;

    void deleteChapter(Novel novel, int index) throws IOException;

    void delete(Novel novel) throws IOException;
}
