package com.team_b.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SliceResponse<T> {
    private List<T> content;
    private boolean hasNext;
    private int page;
}
