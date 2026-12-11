package com.dom.sprout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dom.sprout.dao.TagRepository;
import com.dom.sprout.dto.CreateTagRequest;
import com.dom.sprout.dto.EditTagRequest;
import com.dom.sprout.entity.Tag;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for tag service operations using mocked dependencies. */
@ExtendWith(MockitoExtension.class)
class TagServiceTest {

  private static final Long TAG_ID = 1L;
  private static final String TAG_NAME = "Test tag";
  private static final String UPDATED_TAG_NAME = "Updated tag";

  @Mock private TagRepository tagRepository;

  @InjectMocks private TagServiceImpl tagService;

  private Tag tag;

  @BeforeEach
  void setUp() {
    tag = new Tag();
    tag.setId(TAG_ID);
    tag.setTagName(TAG_NAME);
  }

  @Test
  void shouldReturnAllTags() {
    Tag secondTag = new Tag();
    secondTag.setId(2L);
    secondTag.setTagName("Second tag");

    when(tagRepository.findAll()).thenReturn(List.of(tag, secondTag));

    List<Tag> result = tagService.findAll();

    assertThat(result).containsExactly(tag, secondTag);

    verify(tagRepository).findAll();
  }

  @Test
  void shouldReturnEmptyListWhenNoTagsExist() {
    when(tagRepository.findAll()).thenReturn(List.of());

    List<Tag> result = tagService.findAll();

    assertThat(result).isEmpty();
  }

  @Test
  void shouldFindTagById() {
    when(tagRepository.findById(TAG_ID)).thenReturn(Optional.of(tag));

    Tag result = tagService.findById(TAG_ID);

    assertThat(result).isSameAs(tag);

    verify(tagRepository).findById(TAG_ID);
  }

  @Test
  void shouldThrowExceptionWhenTagNotFound() {
    when(tagRepository.findById(TAG_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> tagService.findById(TAG_ID))
        .isInstanceOf(RuntimeException.class)
        .hasMessage("Tag with id: " + TAG_ID + " not found");
  }

  @Test
  void shouldCreateNewTag() {
    CreateTagRequest request = CreateTagRequest.builder().tagName(TAG_NAME).build();

    when(tagRepository.save(any(Tag.class)))
        .thenAnswer(invocation -> {
          Tag savedTag = invocation.getArgument(0);
          savedTag.setId(TAG_ID);
          return savedTag;
        });

    Tag result = tagService.createNewTag(request);

    assertThat(result.getId()).isEqualTo(TAG_ID);
    assertThat(result.getTagName()).isEqualTo(TAG_NAME);

    verify(tagRepository).save(any(Tag.class));
  }

  @Test
  void shouldEditExistingTag() {
    EditTagRequest request = EditTagRequest.builder().id(TAG_ID).tagName(UPDATED_TAG_NAME).build();

    when(tagRepository.findById(TAG_ID)).thenReturn(Optional.of(tag));

    when(tagRepository.save(tag)).thenReturn(tag);

    Tag result = tagService.editTag(request);

    assertThat(result.getId()).isEqualTo(TAG_ID);
    assertThat(result.getTagName()).isEqualTo(UPDATED_TAG_NAME);

    verify(tagRepository).save(tag);
  }

  @Test
  void shouldThrowExceptionWhenEditingUnknownTag() {
    EditTagRequest request = EditTagRequest.builder().id(TAG_ID).tagName(UPDATED_TAG_NAME).build();

    when(tagRepository.findById(TAG_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> tagService.editTag(request))
        .isInstanceOf(RuntimeException.class)
        .hasMessage("Tag with id: " + TAG_ID + " not found");

    verify(tagRepository, never()).save(any(Tag.class));
  }

  @Test
  void shouldDeleteTagById() {
    tagService.deleteById(TAG_ID);

    verify(tagRepository).deleteById(TAG_ID);
  }
}
